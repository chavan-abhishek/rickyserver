package com.example.ricky_backend_final.controller;

import com.example.ricky_backend_final.entity.Driver;
import com.example.ricky_backend_final.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping
    public ResponseEntity<List<Driver>> getAllDrivers() {
        try {
            List<Driver> drivers = driverService.getAllDrivers();
            return ResponseEntity.ok(drivers);
        } catch (Exception e) {
            System.err.println("Error fetching drivers: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Driver> getDriverById(@PathVariable String id) {
        try {
            return driverService.getDriverById(id)
                    .map(driver -> ResponseEntity.ok(driver))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            System.err.println("Error fetching driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createDriver(@Valid @RequestBody Driver driver) {
        try {
            Driver createdDriver = driverService.createDriver(driver);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdDriver);
        } catch (RuntimeException e) {
            System.err.println("Error creating driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.err.println("Unexpected error creating driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create driver"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDriver(@PathVariable String id, @Valid @RequestBody Driver driver) {
        try {
            Driver updatedDriver = driverService.updateDriver(id, driver);
            return ResponseEntity.ok(updatedDriver);
        } catch (RuntimeException e) {
            System.err.println("Error updating driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.err.println("Unexpected error updating driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update driver"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDriver(@PathVariable String id) {
        try {
            driverService.deleteDriver(id);
            return ResponseEntity.ok(Map.of("message", "Driver deleted successfully"));
        } catch (RuntimeException e) {
            System.err.println("Error deleting driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.err.println("Unexpected error deleting driver: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete driver"));
        }
    }

    // Search endpoints
    @GetMapping("/search/name")
    public ResponseEntity<List<Driver>> searchByName(@RequestParam String driverName) {
        try {
            List<Driver> drivers = driverService.searchDriversByName(driverName);
            return ResponseEntity.ok(drivers);
        } catch (Exception e) {
            System.err.println("Error searching drivers by name: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/phone")
    public ResponseEntity<List<Driver>> searchByPhone(@RequestParam String driverPhone) {
        try {
            List<Driver> drivers = driverService.searchDriversByPhone(driverPhone);
            return ResponseEntity.ok(drivers);
        } catch (Exception e) {
            System.err.println("Error searching drivers by phone: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/license")
    public ResponseEntity<List<Driver>> searchByLicense(@RequestParam String licenseNumber) {
        try {
            List<Driver> drivers = driverService.searchDriversByLicense(licenseNumber);
            return ResponseEntity.ok(drivers);
        } catch (Exception e) {
            System.err.println("Error searching drivers by license: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/vehicle")
    public ResponseEntity<List<Driver>> searchByVehicle(@RequestParam String vehicleNumber) {
        try {
            List<Driver> drivers = driverService.searchDriversByVehicle(vehicleNumber);
            return ResponseEntity.ok(drivers);
        } catch (Exception e) {
            System.err.println("Error searching drivers by vehicle: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Validation endpoint for phone number
    @GetMapping("/validate/phone")
    public ResponseEntity<Map<String, Boolean>> validatePhoneNumber(
            @RequestParam String phone,
            @RequestParam(required = false) String excludeDriverId) {
        try {
            boolean isAvailable = driverService.isPhoneNumberAvailable(phone, excludeDriverId);
            return ResponseEntity.ok(Map.of("available", isAvailable));
        } catch (Exception e) {
            System.err.println("Error validating phone number: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}