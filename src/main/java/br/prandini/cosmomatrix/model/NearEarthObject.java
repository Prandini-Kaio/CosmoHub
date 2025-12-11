package br.prandini.cosmomatrix.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NearEarthObject {
    @JsonProperty("id")
    private String id;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("absolute_magnitude_h")
    private Double absoluteMagnitudeH;
    
    @JsonProperty("estimated_diameter")
    private EstimatedDiameter estimatedDiameter;
    
    @JsonProperty("is_potentially_hazardous_asteroid")
    private Boolean isPotentiallyHazardous;
    
    @JsonProperty("close_approach_data")
    private List<CloseApproach> closeApproachData;
    
    @JsonProperty("orbital_data")
    private OrbitalData orbitalData;

    public NearEarthObject() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getAbsoluteMagnitudeH() {
        return absoluteMagnitudeH;
    }

    public void setAbsoluteMagnitudeH(Double absoluteMagnitudeH) {
        this.absoluteMagnitudeH = absoluteMagnitudeH;
    }

    public EstimatedDiameter getEstimatedDiameter() {
        return estimatedDiameter;
    }

    public void setEstimatedDiameter(EstimatedDiameter estimatedDiameter) {
        this.estimatedDiameter = estimatedDiameter;
    }

    public Boolean getIsPotentiallyHazardous() {
        return isPotentiallyHazardous;
    }

    public void setIsPotentiallyHazardous(Boolean isPotentiallyHazardous) {
        this.isPotentiallyHazardous = isPotentiallyHazardous;
    }

    public List<CloseApproach> getCloseApproachData() {
        return closeApproachData;
    }

    public void setCloseApproachData(List<CloseApproach> closeApproachData) {
        this.closeApproachData = closeApproachData;
    }

    public OrbitalData getOrbitalData() {
        return orbitalData;
    }

    public void setOrbitalData(OrbitalData orbitalData) {
        this.orbitalData = orbitalData;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EstimatedDiameter {
        @JsonProperty("kilometers")
        private DiameterRange kilometers;
        
        @JsonProperty("meters")
        private DiameterRange meters;

        public DiameterRange getKilometers() {
            return kilometers;
        }

        public void setKilometers(DiameterRange kilometers) {
            this.kilometers = kilometers;
        }

        public DiameterRange getMeters() {
            return meters;
        }

        public void setMeters(DiameterRange meters) {
            this.meters = meters;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class DiameterRange {
            @JsonProperty("estimated_diameter_min")
            private Double min;
            
            @JsonProperty("estimated_diameter_max")
            private Double max;

            public Double getMin() {
                return min;
            }

            public void setMin(Double min) {
                this.min = min;
            }

            public Double getMax() {
                return max;
            }

            public void setMax(Double max) {
                this.max = max;
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CloseApproach {
        @JsonProperty("close_approach_date")
        private String closeApproachDate;
        
        @JsonProperty("close_approach_date_full")
        private String closeApproachDateFull;
        
        @JsonProperty("epoch_date_close_approach")
        private Long epochDateCloseApproach;
        
        @JsonProperty("relative_velocity")
        private RelativeVelocity relativeVelocity;
        
        @JsonProperty("miss_distance")
        private MissDistance missDistance;
        
        @JsonProperty("orbiting_body")
        private String orbitingBody;

        public String getCloseApproachDate() {
            return closeApproachDate;
        }

        public void setCloseApproachDate(String closeApproachDate) {
            this.closeApproachDate = closeApproachDate;
        }

        public String getCloseApproachDateFull() {
            return closeApproachDateFull;
        }

        public void setCloseApproachDateFull(String closeApproachDateFull) {
            this.closeApproachDateFull = closeApproachDateFull;
        }

        public RelativeVelocity getRelativeVelocity() {
            return relativeVelocity;
        }

        public void setRelativeVelocity(RelativeVelocity relativeVelocity) {
            this.relativeVelocity = relativeVelocity;
        }

        public MissDistance getMissDistance() {
            return missDistance;
        }

        public void setMissDistance(MissDistance missDistance) {
            this.missDistance = missDistance;
        }

        public String getOrbitingBody() {
            return orbitingBody;
        }

        public void setOrbitingBody(String orbitingBody) {
            this.orbitingBody = orbitingBody;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RelativeVelocity {
            @JsonProperty("kilometers_per_second")
            private String kilometersPerSecond;
            
            @JsonProperty("kilometers_per_hour")
            private String kilometersPerHour;

            public String getKilometersPerSecond() {
                return kilometersPerSecond;
            }

            public void setKilometersPerSecond(String kilometersPerSecond) {
                this.kilometersPerSecond = kilometersPerSecond;
            }

            public String getKilometersPerHour() {
                return kilometersPerHour;
            }

            public void setKilometersPerHour(String kilometersPerHour) {
                this.kilometersPerHour = kilometersPerHour;
            }
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class MissDistance {
            @JsonProperty("astronomical")
            private String astronomical;
            
            @JsonProperty("lunar")
            private String lunar;
            
            @JsonProperty("kilometers")
            private String kilometers;

            public String getAstronomical() {
                return astronomical;
            }

            public void setAstronomical(String astronomical) {
                this.astronomical = astronomical;
            }

            public String getLunar() {
                return lunar;
            }

            public void setLunar(String lunar) {
                this.lunar = lunar;
            }

            public String getKilometers() {
                return kilometers;
            }

            public void setKilometers(String kilometers) {
                this.kilometers = kilometers;
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OrbitalData {
        @JsonProperty("orbital_period")
        private String orbitalPeriod;
        
        @JsonProperty("first_observation_date")
        private String firstObservationDate;
        
        @JsonProperty("last_observation_date")
        private String lastObservationDate;

        public String getOrbitalPeriod() {
            return orbitalPeriod;
        }

        public void setOrbitalPeriod(String orbitalPeriod) {
            this.orbitalPeriod = orbitalPeriod;
        }

        public String getFirstObservationDate() {
            return firstObservationDate;
        }

        public void setFirstObservationDate(String firstObservationDate) {
            this.firstObservationDate = firstObservationDate;
        }

        public String getLastObservationDate() {
            return lastObservationDate;
        }

        public void setLastObservationDate(String lastObservationDate) {
            this.lastObservationDate = lastObservationDate;
        }
    }
}

