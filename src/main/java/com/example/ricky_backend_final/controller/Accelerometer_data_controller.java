package com.example.ricky_backend_final.controller;

import com.example.ricky_backend_final.service.Accelerometer_data_service;
import com.example.ricky_backend_final.entity.Accelerometer_data_class; // <-- Updated import
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accelerometer")
public class Accelerometer_data_controller {

    private final Accelerometer_data_service accelService;

    public Accelerometer_data_controller(Accelerometer_data_service accelService) {
        this.accelService = accelService;
    }

    @PostMapping
    public ResponseEntity<Accelerometer_data_class> createData(@RequestBody Accelerometer_data_class data) { // <-- Updated class name
        return ResponseEntity.ok(accelService.saveData(data));
    }

    @GetMapping
    public ResponseEntity<List<Accelerometer_data_class>> getAll() { // <-- Updated class name
        return ResponseEntity.ok(accelService.getAll());
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Accelerometer_data_class>> getByDriverId(@PathVariable String driverId) { // <-- Updated class name
        return ResponseEntity.ok(accelService.getByDriverId(driverId));
    }

    @GetMapping("/ml/{driverId}")
    public ResponseEntity<List<Accelerometer_data_class>> getMlData(@PathVariable String driverId) { // <-- Updated class name
        return ResponseEntity.ok(accelService.getMlData(driverId));
    }

    @PostMapping("/batch")
    public ResponseEntity<Void> saveAll(@RequestBody List<Accelerometer_data_class> dataList) { // <-- Updated class name
        accelService.saveAll(dataList);
        return ResponseEntity.ok().build();
    }
}
