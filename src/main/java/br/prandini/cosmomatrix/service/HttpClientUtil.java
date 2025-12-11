package br.prandini.cosmomatrix.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.IOException;
import java.util.List;

public class HttpClientUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CloseableHttpClient httpClient = HttpClients.createDefault();

    @SuppressWarnings("unchecked")
    public static <T> T get(String url, Class<T> responseType) throws IOException {
        HttpGet request = new HttpGet(url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                throw new IOException("Resposta vazia da API");
            }
            String jsonResponse = EntityUtils.toString(entity);
            
            if (statusCode != 200) {
                throw new IOException("Erro HTTP " + statusCode + " na requisição: " + jsonResponse.substring(0, Math.min(200, jsonResponse.length())));
            }
            
            if (jsonResponse.trim().startsWith("<!DOCTYPE") || jsonResponse.trim().startsWith("<html")) {
                throw new IOException("Resposta HTML recebida ao invés de JSON. URL pode estar incorreta ou API indisponível.");
            }
            
            if (responseType == String.class) {
                return (T) jsonResponse;
            }
            
            return objectMapper.readValue(jsonResponse, responseType);
        } catch (Exception e) {
            if (e instanceof IOException) {
                throw (IOException) e;
            }
            throw new IOException("Erro ao processar resposta HTTP", e);
        }
    }

    public static <T> List<T> getList(String url, Class<T> elementType) throws IOException {
        HttpGet request = new HttpGet(url);
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                throw new IOException("Resposta vazia da API");
            }
            String jsonResponse = EntityUtils.toString(entity);
            
            if (statusCode != 200) {
                throw new IOException("Erro HTTP " + statusCode + " na requisição: " + jsonResponse.substring(0, Math.min(200, jsonResponse.length())));
            }
            
            if (jsonResponse.trim().startsWith("<!DOCTYPE") || jsonResponse.trim().startsWith("<html")) {
                throw new IOException("Resposta HTML recebida ao invés de JSON. URL pode estar incorreta ou API indisponível.");
            }
            
            return objectMapper.readValue(jsonResponse, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (Exception e) {
            if (e instanceof IOException) {
                throw (IOException) e;
            }
            throw new IOException("Erro ao processar resposta HTTP", e);
        }
    }

    public static void close() throws IOException {
        httpClient.close();
    }
}

