package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.model.IssLocation;
import br.prandini.cosmomatrix.model.IssLocation.IssPosition;

import java.io.IOException;

public class IssLocationService {
    private static final String ISS_LOCATION_URL = "http://api.open-notify.org/iss-now.json";

    public IssLocation getCurrentLocation() throws IOException {
        try {
            return HttpClientUtil.get(ISS_LOCATION_URL, IssLocation.class);
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("HTML")) {
                throw new IOException("API ISS retornou HTML. Verifique se a API está disponível: " + e.getMessage(), e);
            }
            throw e;
        }
    }
    
    public String getFormattedLocation() throws IOException {
        IssLocation location = getCurrentLocation();
        if (location != null && location.getIssPosition() != null) {
            IssPosition pos = location.getIssPosition();
            return String.format("Lat: %s° | Lon: %s°", pos.getLatitude(), pos.getLongitude());
        }
        return "Localização não disponível";
    }
}

