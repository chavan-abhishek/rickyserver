package com.example.ricky_backend_final.websockets.livelocation_websockets;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Controller
public class LiveLocationController {

    // Delhi city center for geofencing
    private static final double CENTER_LAT = 28.6139;
    private static final double CENTER_LON = 77.2090;
    private static final double RADIUS_METERS = 3000; // 3km radius

    private final SimpMessagingTemplate messagingTemplate;
    private final JdbcTemplate jdbcTemplate;

    public LiveLocationController(SimpMessagingTemplate messagingTemplate, JdbcTemplate jdbcTemplate) {
        this.messagingTemplate = messagingTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    // WebSocket message mapping for real-time location
    @MessageMapping("/location")
    public void handleLiveLocation(LocationMessage message) {
        processLocationUpdate(message);
    }

    // REST endpoint for location updates
    @PostMapping("/api/location/update")
    @ResponseBody
    public Map<String, Object> updateLocation(@RequestBody LocationMessage message) {
        return processLocationUpdate(message);
    }

    private Map<String, Object> processLocationUpdate(LocationMessage message) {
        Double lat = message.getLatitude();
        Double lon = message.getLongitude();
        String driverId = message.getDriverId();

        boolean outside = isOutsideGeofence(lat, lon, CENTER_LAT, CENTER_LON, RADIUS_METERS);

        if (outside) {
            // Create geofence violation SOS alert
            createGeofenceViolationAlert(driverId, lat, lon);
            
            // Send real-time geofence alert
            String alertMessage = "⚠️ GEOFENCE VIOLATION: Driver " + driverId + 
                                " exited authorized area at " + lat + ", " + lon;
            messagingTemplate.convertAndSend("/topic/geofence-alerts", Map.of(
                "driverId", driverId,
                "latitude", lat,
                "longitude", lon,
                "message", alertMessage,
                "timestamp", LocalDateTime.now().toString(),
                "type", "GEOFENCE_VIOLATION"
            ));
        }

        // Always send live location update
        messagingTemplate.convertAndSend("/topic/live-location", Map.of(
            "driverId", driverId,
            "latitude", lat,
            "longitude", lon,
            "insideGeofence", !outside,
            "timestamp", LocalDateTime.now().toString()
        ));
        
        System.out.println("📍 Location update: Driver " + driverId + 
                          " at " + lat + ", " + lon + 
                          (outside ? " [OUTSIDE GEOFENCE - ALERT SENT]" : " [INSIDE GEOFENCE]"));

        return Map.of(
            "success", true,
            "driverId", driverId,
            "insideGeofence", !outside,
            "distance", calculateDistance(lat, lon, CENTER_LAT, CENTER_LON),
            "message", outside ? "Geofence violation detected" : "Location updated"
        );
    }

    private void createGeofenceViolationAlert(String driverId, double lat, double lon) {
        try {
            String alertId = "GEOFENCE-" + UUID.randomUUID();
            
            // Save to database
            jdbcTemplate.update(
                "INSERT INTO sos_alerts (id, driver_id, latitude, longitude, timestamp, status) VALUES (?, ?, ?, ?, ?, ?)",
                alertId, driverId, lat, lon, LocalDateTime.now(), "ACTIVE"
            );

            // Send to SOS alerts topic
            messagingTemplate.convertAndSend("/topic/sos-alerts", Map.of(
                "id", alertId,
                "type", "GEOFENCE",
                "driverId", driverId,
                "latitude", lat,
                "longitude", lon,
                "timestamp", LocalDateTime.now().toString(),
                "message", "Vehicle exited designated geofence area"
            ));

            System.out.println("🚨 Geofence SOS Alert created: " + alertId);
            
        } catch (Exception e) {
            System.err.println("Error creating geofence alert: " + e.getMessage());
        }
    }

    private boolean isOutsideGeofence(double lat, double lon,
                                      double centerLat, double centerLon, double radiusMeters) {
        double distance = calculateDistance(lat, lon, centerLat, centerLon);
        return distance > radiusMeters;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371000; // meters

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadius * c;
    }

    // Get geofence info endpoint
    @GetMapping("/api/geofence/info")
    @ResponseBody
    public Map<String, Object> getGeofenceInfo() {
        return Map.of(
            "centerLat", CENTER_LAT,
            "centerLon", CENTER_LON,
            "radiusMeters", RADIUS_METERS,
            "radiusKm", RADIUS_METERS / 1000.0,
            "active", true
        );
    }
}
