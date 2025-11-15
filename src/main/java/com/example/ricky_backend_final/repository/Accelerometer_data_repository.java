package com.example.ricky_backend_final.repository;

import com.example.ricky_backend_final.entity.Accelerometer_data_class; // <-- Updated import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Accelerometer_data_repository extends JpaRepository<Accelerometer_data_class, Integer> { // <-- Updated class name

    List<Accelerometer_data_class> findAllByDriverId(String driverId); // <-- Updated class name

    @Query("SELECT a FROM Accelerometer_data_class a WHERE a.driverId = :driverid") // <-- Updated class name in query
    List<Accelerometer_data_class> getMlData(@Param("driverid") String driverid); // <-- Updated class name
}
