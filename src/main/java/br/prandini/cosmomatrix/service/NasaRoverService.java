package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.config.ConfigManager;
import br.prandini.cosmomatrix.model.MarsPhoto;
import br.prandini.cosmomatrix.model.MarsPhotoResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NasaRoverService {
    private static final String BASE_URL = "https://api.nasa.gov/mars-photos/api/v1/rovers";
    private final ConfigManager configManager;

    public NasaRoverService() {
        this.configManager = ConfigManager.getInstance();
    }

    public List<MarsPhoto> getPhotos(String rover, Integer sol) throws IOException {
        String apiKey = configManager.getNasaApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IOException("Chave da API NASA não configurada");
        }
        
        String roverName = rover.toLowerCase();
        String url = BASE_URL + "/" + roverName + "/photos?sol=" + sol + "&api_key=" + apiKey;
        
        try {
            MarsPhotoResponse response = HttpClientUtil.get(url, MarsPhotoResponse.class);
            return response != null && response.getPhotos() != null ? response.getPhotos() : new ArrayList<>();
        } catch (IOException e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null) {
                if (errorMsg.contains("404")) {
                    throw new IOException("Endpoint não encontrado (404). Verifique se o rover '" + roverName + "' e sol " + sol + " são válidos. URL: " + url, e);
                }
                if (errorMsg.contains("HTML")) {
                    throw new IOException("NASA Mars Rover API retornou HTML. Verifique se a API está disponível e a chave está válida.", e);
                }
            }
            throw e;
        }
    }

    public List<MarsPhoto> getPhotos(String rover, Integer sol, String camera) throws IOException {
        String apiKey = configManager.getNasaApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IOException("Chave da API NASA não configurada");
        }
        
        String url = BASE_URL + "/" + rover.toLowerCase() + "/photos?sol=" + sol + "&camera=" + camera.toLowerCase() + "&api_key=" + apiKey;
        
        try {
            MarsPhotoResponse response = HttpClientUtil.get(url, MarsPhotoResponse.class);
            return response != null && response.getPhotos() != null ? response.getPhotos() : new ArrayList<>();
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("HTML")) {
                throw new IOException("NASA Mars Rover API retornou HTML. Verifique se a API está disponível e a chave está válida: " + e.getMessage(), e);
            }
            throw e;
        }
    }
}

