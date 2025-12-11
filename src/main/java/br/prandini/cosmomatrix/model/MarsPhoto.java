package br.prandini.cosmomatrix.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MarsPhoto {
    private Integer id;

    private Integer sol;
    
    @JsonProperty("img_src")
    private String imgSrc;
    
    @JsonProperty("earth_date")
    private String earthDate;
    
    private Camera camera;

    private Rover rover;

    public MarsPhoto() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSol() {
        return sol;
    }

    public void setSol(Integer sol) {
        this.sol = sol;
    }

    public String getImgSrc() {
        return imgSrc;
    }

    public void setImgSrc(String imgSrc) {
        this.imgSrc = imgSrc;
    }

    public String getEarthDate() {
        return earthDate;
    }

    public void setEarthDate(String earthDate) {
        this.earthDate = earthDate;
    }

    public Camera getCamera() {
        return camera;
    }

    public void setCamera(Camera camera) {
        this.camera = camera;
    }

    public Rover getRover() {
        return rover;
    }

    public void setRover(Rover rover) {
        this.rover = rover;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Camera {
        private Integer id;
        private String name;
        
        @JsonProperty("rover_id")
        private Integer roverId;
        
        @JsonProperty("full_name")
        private String fullName;

        public Camera() {
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getRoverId() {
            return roverId;
        }

        public void setRoverId(Integer roverId) {
            this.roverId = roverId;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Rover {
        private Integer id;
        private String name;
        
        @JsonProperty("landing_date")
        private String landingDate;
        
        @JsonProperty("launch_date")
        private String launchDate;
        
        private String status;

        public Rover() {
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLandingDate() {
            return landingDate;
        }

        public void setLandingDate(String landingDate) {
            this.landingDate = landingDate;
        }

        public String getLaunchDate() {
            return launchDate;
        }

        public void setLaunchDate(String launchDate) {
            this.launchDate = launchDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}

