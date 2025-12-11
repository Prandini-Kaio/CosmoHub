package br.prandini.cosmomatrix.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SatelliteResponse {
    private List<Satellite> data;
    private List<Satellite> satellites;
    private List<Satellite> results;
    private String message;
    private Boolean success;

    public SatelliteResponse() {
    }

    public List<Satellite> getData() {
        return data;
    }

    public void setData(List<Satellite> data) {
        this.data = data;
    }

    public List<Satellite> getSatellites() {
        return satellites;
    }

    public void setSatellites(List<Satellite> satellites) {
        this.satellites = satellites;
    }

    public List<Satellite> getResults() {
        return results;
    }

    public void setResults(List<Satellite> results) {
        this.results = results;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public boolean isError() {
        return message != null && !message.isEmpty();
    }
}

