package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.config.ConfigManager;
import br.prandini.cosmomatrix.model.Satellite;
import br.prandini.cosmomatrix.model.SatelliteResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CnsaService {
    private final ConfigManager configManager;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CloseableHttpClient httpClient = HttpClients.createDefault();
    
    private static final String GLOBAL_SPACE_LAUNCHES_HOST = "space-launches.p.rapidapi.com";
    private static final String GLOBAL_SPACE_LAUNCHES_URL = "https://space-launches.p.rapidapi.com/launches?limit=10&country=China";

    public CnsaService() {
        this.configManager = ConfigManager.getInstance();
    }

    public List<Satellite> getSatellites() throws IOException {
        String apiKey = configManager.getRapidApiKey();
        
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_KEY_HERE")) {
            System.out.println("Chave RapidAPI não configurada. Usando dados mock de missões chinesas.");
            return getMockChineseMissions();
        }
        
        List<Satellite> result = getChineseSpaceLaunches(apiKey);
        if (result == null || result.isEmpty()) {
            System.out.println("API não retornou dados. Usando dados mock de missões chinesas conhecidas.");
            return getMockChineseMissions();
        }
        return result;
    }
    
    private List<Satellite> getMockChineseMissions() {
        List<Satellite> missions = new ArrayList<>();
        
        Satellite tiangong = new Satellite();
        tiangong.setName("Tiangong Space Station");
        tiangong.setMissionName("Tiangong");
        tiangong.setCountry("China");
        tiangong.setStatus("Operational");
        tiangong.setLaunchDate("2021-04-29");
        tiangong.setDescription("Estação Espacial Chinesa Tiangong (Palácio Celestial)");
        tiangong.setOperator("CNSA");
        missions.add(tiangong);
        
        Satellite tianwen1 = new Satellite();
        tianwen1.setName("Tianwen-1");
        tianwen1.setMissionName("Tianwen-1");
        tianwen1.setCountry("China");
        tianwen1.setStatus("Active");
        tianwen1.setLaunchDate("2020-07-23");
        tianwen1.setDescription("Missão chinesa a Marte - orbitador, aterrissador e rover");
        tianwen1.setOperator("CNSA");
        missions.add(tianwen1);
        
        Satellite change5 = new Satellite();
        change5.setName("Chang'e 5");
        change5.setMissionName("Chang'e 5");
        change5.setCountry("China");
        change5.setStatus("Completed");
        change5.setLaunchDate("2020-11-23");
        change5.setDescription("Missão de retorno de amostras lunares");
        change5.setOperator("CNSA");
        missions.add(change5);
        
        Satellite change4 = new Satellite();
        change4.setName("Chang'e 4");
        change4.setMissionName("Chang'e 4");
        change4.setCountry("China");
        change4.setStatus("Active");
        change4.setLaunchDate("2018-12-07");
        change4.setDescription("Primeira missão a pousar no lado afastado da Lua");
        change4.setOperator("CNSA");
        missions.add(change4);
        
        return missions;
    }
    
    private List<Satellite> getChineseSpaceLaunches(String apiKey) {
        HttpGet request = new HttpGet(GLOBAL_SPACE_LAUNCHES_URL);
        request.setHeader("X-RapidAPI-Key", apiKey);
        request.setHeader("X-RapidAPI-Host", GLOBAL_SPACE_LAUNCHES_HOST);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                System.err.println("Resposta vazia da API de lançamentos espaciais");
                return new ArrayList<>();
            }
            
            String jsonResponse;
            try {
                jsonResponse = EntityUtils.toString(entity);
            } catch (ParseException e) {
                System.err.println("Erro ao parsear resposta HTTP: " + e.getMessage());
                return new ArrayList<>();
            }
            
            if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
                return new ArrayList<>();
            }
            
            if (statusCode != 200) {
                System.err.println("Erro HTTP " + statusCode + " ao buscar lançamentos chineses");
                System.err.println("Resposta: " + jsonResponse);
                return new ArrayList<>();
            }
            
            try {
                JsonNode rootNode = objectMapper.readTree(jsonResponse);
                
                if (rootNode.has("message")) {
                    String message = rootNode.get("message").asText();
                    System.err.println("API retornou mensagem de erro: " + message);
                    System.err.println("Nota: A API pode não existir ou ter sido alterada. Verifique a documentação do RapidAPI.");
                    return new ArrayList<>();
                }
                
                if (rootNode.isArray()) {
                    return objectMapper.readValue(jsonResponse, 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Satellite.class));
                }
                
                if (rootNode.has("data") && rootNode.get("data").isArray()) {
                    return objectMapper.convertValue(rootNode.get("data"),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Satellite.class));
                }
                
                if (rootNode.has("results") && rootNode.get("results").isArray()) {
                    return objectMapper.convertValue(rootNode.get("results"),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Satellite.class));
                }
                
                SatelliteResponse satelliteResponse = objectMapper.readValue(jsonResponse, SatelliteResponse.class);
                
                if (satelliteResponse.isError()) {
                    System.err.println("Erro da API: " + satelliteResponse.getMessage());
                    return new ArrayList<>();
                }
                
                if (satelliteResponse.getData() != null) {
                    return satelliteResponse.getData();
                }
                
                if (satelliteResponse.getSatellites() != null) {
                    return satelliteResponse.getSatellites();
                }
                
                if (satelliteResponse.getResults() != null) {
                    return satelliteResponse.getResults();
                }
                
                System.err.println("Formato de resposta não reconhecido: " + jsonResponse.substring(0, Math.min(200, jsonResponse.length())));
                return new ArrayList<>();
                
            } catch (Exception e) {
                System.err.println("Erro ao deserializar resposta: " + e.getMessage());
                System.err.println("Resposta recebida: " + jsonResponse.substring(0, Math.min(200, jsonResponse.length())));
                return new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Erro ao fazer requisição: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}

