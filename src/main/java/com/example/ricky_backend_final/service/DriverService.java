package com.example.ricky_backend_final.service;

import com.example.ricky_backend_final.entity.Driver;
import com.example.ricky_backend_final.repository.DriverRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public Optional<Driver> getDriverById(String id) {
        return driverRepository.findById(id);
    }

    public Driver createDriver(Driver driver) {
        // Check if phone number already exists
        if (driverRepository.findByDriverPhone(driver.getDriverPhone()).isPresent()) {
            throw new RuntimeException("Driver with phone number " + driver.getDriverPhone() + " already exists");
        }
        
        // Generate ID if not provided
        if (driver.getDriverId() == null || driver.getDriverId().isEmpty()) {
            driver.setDriverId("DRIVER-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // Set default active status if null
        if (driver.getActive() == null) {
            driver.setActive(true);
        }
        
        return driverRepository.save(driver);
    }

    public Driver updateDriver(String id, Driver updatedDriver) {
        return driverRepository.findById(id)
            .map(existingDriver -> {
                // Check if phone number is being changed to one that already exists
                if (!existingDriver.getDriverPhone().equals(updatedDriver.getDriverPhone())) {
                    if (driverRepository.existsByDriverPhoneAndDriverIdNot(updatedDriver.getDriverPhone(), id)) {
                        throw new RuntimeException("Phone number " + updatedDriver.getDriverPhone() + " is already registered with another driver");
                    }
                }
                
                // Update fields
                existingDriver.setDriverName(updatedDriver.getDriverName());
                existingDriver.setDriverPhone(updatedDriver.getDriverPhone());
                existingDriver.setLicenseNumber(updatedDriver.getLicenseNumber());
                if (updatedDriver.getActive() != null) {
                    existingDriver.setActive(updatedDriver.getActive());
                }
                
                return driverRepository.save(existingDriver);
            })
            .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));
    }

    public void deleteDriver(String id) {
        if (!driverRepository.existsById(id)) {
            throw new RuntimeException("Driver not found with id: " + id);
        }
        driverRepository.deleteById(id);
    }

    // Search methods
    public List<Driver> searchDriversByName(String name) {
        return driverRepository.findByDriverNameContainingIgnoreCase(name);
    }

    public List<Driver> searchDriversByPhone(String phone) {
        return driverRepository.findByDriverPhoneContaining(phone);
    }

    public List<Driver> searchDriversByLicense(String license) {
        return driverRepository.findByLicenseNumberContainingIgnoreCase(license);
    }

    public List<Driver> searchDriversByVehicle(String plateNumber) {
        return driverRepository.findByVehiclePlateNumberContainingIgnoreCase(plateNumber);
    }

    public List<Driver> getActiveDrivers() {
        return driverRepository.findByActiveTrue();
    }

    public List<Driver> getInactiveDrivers() {
        return driverRepository.findByActiveFalse();
    }

    // Validation method
    public boolean isPhoneNumberAvailable(String phone, String excludeDriverId) {
        if (excludeDriverId != null) {
            return !driverRepository.existsByDriverPhoneAndDriverIdNot(phone, excludeDriverId);
        }
        return !driverRepository.findByDriverPhone(phone).isPresent();
    }
}