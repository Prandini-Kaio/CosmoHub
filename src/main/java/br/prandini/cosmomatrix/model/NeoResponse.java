package br.prandini.cosmomatrix.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NeoResponse {
    @JsonProperty("element_count")
    private Integer elementCount;
    
    @JsonProperty("near_earth_objects")
    private java.util.Map<String, List<NearEarthObject>> nearEarthObjects;

    public NeoResponse() {
    }

    public Integer getElementCount() {
        return elementCount;
    }

    public void setElementCount(Integer elementCount) {
        this.elementCount = elementCount;
    }

    public java.util.Map<String, List<NearEarthObject>> getNearEarthObjects() {
        return nearEarthObjects;
    }

    public void setNearEarthObjects(java.util.Map<String, List<NearEarthObject>> nearEarthObjects) {
        this.nearEarthObjects = nearEarthObjects;
    }
    
    public List<NearEarthObject> getAllObjects() {
        if (nearEarthObjects == null || nearEarthObjects.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return nearEarthObjects.values().stream()
                .flatMap(List::stream)
                .collect(java.util.stream.Collectors.toList());
    }
}

