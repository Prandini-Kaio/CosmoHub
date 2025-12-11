package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.config.ConfigManager;
import br.prandini.cosmomatrix.model.Apod;

import java.io.IOException;

public class NasaApodService {
    private static final String BASE_URL = "https://api.nasa.gov/planetary/apod";
    private final ConfigManager configManager;

    public NasaApodService() {
        this.configManager = ConfigManager.getInstance();
    }

    public Apod getApod() throws IOException {
        String apiKey = configManager.getNasaApiKey();
        String url = BASE_URL + "?api_key=" + apiKey;
        return HttpClientUtil.get(url, Apod.class);
    }

    public Apod getApod(String date) throws IOException {
        String apiKey = configManager.getNasaApiKey();
        String url = BASE_URL + "?api_key=" + apiKey + "&date=" + date;
        return HttpClientUtil.get(url, Apod.class);
    }
}

