package com.example.ricky_backend_final.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "acceloremeter_data_class")
public class Accelerometer_data_class {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "driver_id")
    private String driverId;

    private Timestamp timestamp;

    private Double lat;
    private Double lon;

    // Fix: Match database column names exactly
    @Column(name = "accel_x")
    private Double accel_x;
    
    @Column(name = "accel_y")
    private Double accel_y;
    
    @Column(name = "accel_z")
    private Double accel_z;
    
    @Column(name = "gyro_x")
    private Double gyro_x;
    
    @Column(name = "gyro_y")
    private Double gyro_y;
    
    @Column(name = "gyro_z")
    private Double gyro_z;

    // Default constructor
    public Accelerometer_data_class() {}

    // Constructor
    public Accelerometer_data_class(String driverId, Timestamp timestamp, 
                                   Double lat, Double lon,
                                   Double accel_x, Double accel_y, Double accel_z,
                                   Double gyro_x, Double gyro_y, Double gyro_z) {
        this.driverId = driverId;
        this.timestamp = timestamp;
        this.lat = lat;
        this.lon = lon;
        this.accel_x = accel_x;
        this.accel_y = accel_y;
        this.accel_z = accel_z;
        this.gyro_x = gyro_x;
        this.gyro_y = gyro_y;
        this.gyro_z = gyro_z;
    }

    // Getters and Setters - Fixed naming
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }

    public Double getAccel_x() { return accel_x; }
    public void setAccel_x(Double accel_x) { this.accel_x = accel_x; }

    public Double getAccel_y() { return accel_y; }
    public void setAccel_y(Double accel_y) { this.accel_y = accel_y; }

    public Double getAccel_z() { return accel_z; }
    public void setAccel_z(Double accel_z) { this.accel_z = accel_z; }

    public Double getGyro_x() { return gyro_x; }
    public void setGyro_x(Double gyro_x) { this.gyro_x = gyro_x; }

    public Double getGyro_y() { return gyro_y; }
    public void setGyro_y(Double gyro_y) { this.gyro_y = gyro_y; }

    public Double getGyro_z() { return gyro_z; }
    public void setGyro_z(Double gyro_z) { this.gyro_z = gyro_z; }
}
