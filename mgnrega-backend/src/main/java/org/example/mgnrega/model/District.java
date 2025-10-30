package org.example.mgnrega.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "districts")
public class District {
    @Id
    private String code;
    private String name;
    private String state;
    private Double lat;
    private Double lon;

    public District() {}

    public District(String code, String name, String state) {
        this.code = code;
        this.name = name;
        this.state = state;
    }

    // getters and setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }
}
