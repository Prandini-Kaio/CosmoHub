package br.prandini.cosmomatrix.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static final String CONFIG_FILE = "config.properties";
    private static ConfigManager instance;
    private Properties properties;

    private ConfigManager() {
        loadProperties();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadProperties() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                System.err.println("Arquivo config.properties não encontrado. Usando valores padrão.");
                loadDefaults();
                return;
            }
            properties.load(input);
        } catch (IOException e) {
            System.err.println("Erro ao carregar config.properties: " + e.getMessage());
            loadDefaults();
        }
    }

    private void loadDefaults() {
        properties.setProperty("nasa_api_key", "DEMO_KEY");
        properties.setProperty("rapidapi_key", "");
        properties.setProperty("rapidapi_host", "");
    }

    public String getNasaApiKey() {
        return properties.getProperty("nasa_api_key", "DEMO_KEY");
    }

    public String getRapidApiKey() {
        return properties.getProperty("rapidapi_key", "");
    }

    public String getRapidApiHost() {
        return properties.getProperty("rapidapi_host", "");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}

