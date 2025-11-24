package com.example.weatherapp.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "search_history")
public class SearchHistory {
    @Id
    private String id;
    private String city;
    private Date searchedAt;
    private double temperature;
    private String query;
    private Double latitude;
    private Double longitude;
    private String rawJson;

    public SearchHistory() {
    }

    public SearchHistory(String city, Date searchedAt, double temperature) {
        this.city = city;
        this.searchedAt = searchedAt;
        this.temperature = temperature;
    }

    public SearchHistory(String city, String query, Date searchedAt, double temperature, Double latitude, Double longitude, String rawJson) {
        this.city = city;
        this.query = query;
        this.searchedAt = searchedAt;
        this.temperature = temperature;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rawJson = rawJson;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getSearchedAt() {
        return searchedAt;
    }

    public void setSearchedAt(Date searchedAt) {
        this.searchedAt = searchedAt;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getRawJson() {
        return rawJson;
    }

    public void setRawJson(String rawJson) {
        this.rawJson = rawJson;
    }
}
