package com.example.model;

import java.time.LocalDateTime;

public class UserLoginHistory {

    public String lastCountry;
    public double lastLat;
    public double lastLon;
    public LocalDateTime lastLoginTime;

    public UserLoginHistory(String country, double lat, double lon) {
        this.lastCountry = country;
        this.lastLat = lat;
        this.lastLon = lon;
        this.lastLoginTime = LocalDateTime.now();
    }
}
