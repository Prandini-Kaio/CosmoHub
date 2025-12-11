package br.prandini.cosmomatrix.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Satellite {
    private String id;
    private String name;
    private String status;
    
    @JsonProperty("launch_date")
    private String launchDate;
    
    @JsonProperty("launchDate")
    private String launchDateAlt;
    
    private String description;
    private String country;
    
    @JsonProperty("mission_name")
    private String missionName;
    
    @JsonProperty("missionName")
    private String missionNameAlt;
    
    @JsonProperty("launch_site")
    private String launchSite;
    
    @JsonProperty("rocket")
    private String rocket;
    
    @JsonProperty("operator")
    private String operator;

    public Satellite() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        if (name != null && !name.isEmpty()) {
            return name;
        }
        if (missionName != null && !missionName.isEmpty()) {
            return missionName;
        }
        return missionNameAlt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLaunchDate() {
        return launchDate != null ? launchDate : launchDateAlt;
    }

    public void setLaunchDate(String launchDate) {
        this.launchDate = launchDate;
    }

    public void setLaunchDateAlt(String launchDateAlt) {
        this.launchDateAlt = launchDateAlt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getMissionName() {
        return missionName != null ? missionName : missionNameAlt;
    }

    public void setMissionName(String missionName) {
        this.missionName = missionName;
    }

    public void setMissionNameAlt(String missionNameAlt) {
        this.missionNameAlt = missionNameAlt;
    }

    public String getLaunchSite() {
        return launchSite;
    }

    public void setLaunchSite(String launchSite) {
        this.launchSite = launchSite;
    }

    public String getRocket() {
        return rocket;
    }

    public void setRocket(String rocket) {
        this.rocket = rocket;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}
