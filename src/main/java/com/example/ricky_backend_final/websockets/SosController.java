package com.example.ricky_backend_final.websockets;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sos")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class SosController {

    private final SimpMessagingTemplate messagingTemplate;
    private final JdbcTemplate jdbcTemplate;

    public SosController(SimpMessagingTemplate messagingTemplate, JdbcTemplate jdbcTemplate) {
        this.messagingTemplate = messagingTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Handle SOS alerts with database persistence
    @PostMapping("/alert")
    public ResponseEntity<SosAlert> handleSos(@RequestBody Map<String, Object> sosData) {
        try {
            String type = sosData.getOrDefault("type", "SOS_BUTTON").toString();
            double latitude = Double.parseDouble(sosData.get("latitude").toString());
            double longitude = Double.parseDouble(sosData.get("longitude").toString());
            String driverId = sosData.getOrDefault("driverId", "AUTO-001").toString();

            String message = generateMessage(type);
            String alertId = "SOS-" + UUID.randomUUID();

            SosAlert alert = new SosAlert(
                alertId,
                type.toUpperCase(),
                latitude,
                longitude,
                LocalDateTime.now().toString(),
                message
            );

            // Save to database
            jdbcTemplate.update(
                "INSERT INTO sos_alerts (id, driver_id, latitude, longitude, timestamp, status) VALUES (?, ?, ?, ?, ?, ?)",
                alertId, driverId, latitude, longitude, LocalDateTime.now(), "ACTIVE"
            );

            // Send to WebSocket for real-time updates
            messagingTemplate.convertAndSend("/topic/sos-alerts", alert);

            System.out.println("🚨 SOS Alert: " + type + " at " + latitude + ", " + longitude);
            return ResponseEntity.ok(alert);

        } catch (Exception e) {
            System.err.println("Error processing SOS alert: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // Get all SOS alerts
    @GetMapping("/alerts")
    public ResponseEntity<List<Map<String, Object>>> getAllAlerts() {
        try {
            List<Map<String, Object>> alerts = jdbcTemplate.queryForList(
                "SELECT * FROM sos_alerts ORDER BY timestamp DESC"
            );
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get active SOS alerts
    @GetMapping("/alerts/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveAlerts() {
        try {
            List<Map<String, Object>> alerts = jdbcTemplate.queryForList(
                "SELECT * FROM sos_alerts WHERE status = 'ACTIVE' ORDER BY timestamp DESC"
            );
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // **FIX: Acknowledge SOS alert** (This was missing)
    @PutMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<Map<String, Object>> acknowledgeAlert(@PathVariable String alertId) {
        try {
            // Update database
            int rowsUpdated = jdbcTemplate.update(
                "UPDATE sos_alerts SET acknowledged = true, status = 'RESOLVED' WHERE id = ?",
                alertId
            );
            
            if (rowsUpdated > 0) {
                // Send update to WebSocket
                Map<String, Object> updateData = Map.of(
                    "alertId", alertId, 
                    "status", "RESOLVED",
                    "acknowledged", true,
                    "timestamp", LocalDateTime.now().toString()
                );
                
                messagingTemplate.convertAndSend("/topic/sos-updates", updateData);
                
                System.out.println("✅ SOS Alert acknowledged: " + alertId);
                return ResponseEntity.ok(Map.of(
                    "success", true, 
                    "alertId", alertId, 
                    "status", "RESOLVED",
                    "message", "Alert acknowledged successfully"
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            System.err.println("Error acknowledging SOS alert: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    private String generateMessage(String type) {
        return switch (type.toUpperCase()) {
            case "CRASH" -> "🚨 Crash detected! Possible accident nearby.";
            case "SOS_BUTTON" -> "🆘 SOS button manually pressed!";
            case "GEOFENCE" -> "⚠️ Vehicle exited designated geofence area.";
            case "OVERSPEED" -> "⚡ Overspeeding detected!";
            default -> "🔔 General SOS alert received.";
        };
    }
}
