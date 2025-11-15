package com.example.ricky_backend_final.repository;

import com.example.ricky_backend_final.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {
    
    // Find by phone number
    Optional<Driver> findByDriverPhone(String driverPhone);
    
    // Check if phone exists for a different driver
    @Query("SELECT COUNT(d) > 0 FROM Driver d WHERE d.driverPhone = :phone AND d.driverId != :driverId")
    boolean existsByDriverPhoneAndDriverIdNot(@Param("phone") String phone, @Param("driverId") String driverId);
    
    // Search methods
    List<Driver> findByDriverNameContainingIgnoreCase(String driverName);
    List<Driver> findByDriverPhoneContaining(String driverPhone);
    List<Driver> findByLicenseNumberContainingIgnoreCase(String licenseNumber);
    
    // Find by vehicle plate number
    @Query("SELECT d FROM Driver d JOIN d.vehicle v WHERE UPPER(v.plateNumber) LIKE UPPER(CONCAT('%', :plateNumber, '%'))")
    List<Driver> findByVehiclePlateNumberContainingIgnoreCase(@Param("plateNumber") String plateNumber);
    
    // Find active drivers
    List<Driver> findByActiveTrue();
    
    // Find inactive drivers
    List<Driver> findByActiveFalse();
}