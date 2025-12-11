package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.config.ConfigManager;
import br.prandini.cosmomatrix.model.NeoResponse;
import br.prandini.cosmomatrix.model.NearEarthObject;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NasaNeoService {
    private static final String BASE_URL = "https://api.nasa.gov/neo/rest/v1";
    private final ConfigManager configManager;

    public NasaNeoService() {
        this.configManager = ConfigManager.getInstance();
    }

    public List<NearEarthObject> getNearEarthObjectsToday() throws IOException {
        String apiKey = configManager.getNasaApiKey();
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("DEMO_KEY")) {
            throw new IOException("Chave da API NASA não configurada ou é a chave de demonstração. Por favor, obtenha uma chave real em https://api.nasa.gov/");
        }

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String url = BASE_URL + "/feed?start_date=" + today + "&end_date=" + today + "&api_key=" + apiKey;

        try {
            NeoResponse response = HttpClientUtil.get(url, NeoResponse.class);
            if (response != null && response.getNearEarthObjects() != null) {
                return response.getAllObjects();
            }
            return new ArrayList<>();
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("HTML")) {
                throw new IOException("NASA NEO API retornou HTML. Verifique se a API está disponível e a chave está válida: " + e.getMessage(), e);
            }
            throw e;
        }
    }

    public List<NearEarthObject> getNearEarthObjectsThisWeek() throws IOException {
        String apiKey = configManager.getNasaApiKey();
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("DEMO_KEY")) {
            throw new IOException("Chave da API NASA não configurada ou é a chave de demonstração.");
        }

        LocalDate today = LocalDate.now();
        LocalDate weekLater = today.plusDays(7);
        String startDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDate = weekLater.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String url = BASE_URL + "/feed?start_date=" + startDate + "&end_date=" + endDate + "&api_key=" + apiKey;

        try {
            NeoResponse response = HttpClientUtil.get(url, NeoResponse.class);
            if (response != null && response.getNearEarthObjects() != null) {
                return response.getAllObjects();
            }
            return new ArrayList<>();
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("HTML")) {
                throw new IOException("NASA NEO API retornou HTML. Verifique se a API está disponível e a chave está válida: " + e.getMessage(), e);
            }
            throw e;
        }
    }
}

