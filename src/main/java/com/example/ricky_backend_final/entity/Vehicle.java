package com.example.ricky_backend_final.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.UUID;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @Column(name = "vehicle_id")
    private String vehicleId;

    @Column(name = "plate_number")
    private String plateNumber;

    @OneToOne
    @JoinColumn(name = "driver_id", unique = true)
    @JsonBackReference
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Driver driver;

    // Default constructor
    public Vehicle() {}

    // Constructor
    public Vehicle(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    @PrePersist
    public void prePersist() {
        if (this.vehicleId == null || this.vehicleId.trim().isEmpty()) {
            this.vehicleId = "VEH-" + UUID.randomUUID().toString().substring(0, 8);
        }
    }

    // Getters & Setters
    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleId='" + vehicleId + '\'' +
                ", plateNumber='" + plateNumber + '\'' +
                '}';
    }
}
