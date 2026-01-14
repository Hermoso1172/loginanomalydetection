package com.example.service;

import com.example.model.UserLoginHistory;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginAnomalyService {

    private final GeoIPService geoIPService;
    private final Map<String, UserLoginHistory> userHistory = new HashMap<>();

    public LoginAnomalyService(GeoIPService geoIPService) {
        this.geoIPService = geoIPService;
    }

    public boolean isSuspicious(String userId, String ip) {
        try {
            JSONObject geo = geoIPService.getLocation(ip);

            String country = geo.getString("country");
            double lat = geo.getDouble("lat");
            double lon = geo.getDouble("lon");

            if (!userHistory.containsKey(userId)) {
                userHistory.put(userId, new UserLoginHistory(country, lat, lon));
                return false;
            }

            UserLoginHistory last = userHistory.get(userId);

            // Rule 1: Country change
            if (!last.lastCountry.equals(country)) {
                return true;
            }

            // Rule 2: Impossible travel
            long minutes = Duration.between(last.lastLoginTime, LocalDateTime.now()).toMinutes();
            double distance = distanceKm(last.lastLat, last.lastLon, lat, lon);

            if (distance > 500 && minutes < 60) {
                return true;
            }

            // Update history
            last.lastCountry = country;
            last.lastLat = lat;
            last.lastLon = lon;
            last.lastLoginTime = LocalDateTime.now();

            return false;

        } catch (Exception e) {
            return true; // fail-safe
        }
    }

    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
