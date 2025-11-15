package com.example.ricky_backend_final.service;

import com.example.ricky_backend_final.entity.Accelerometer_data_class; // <-- Updated import
import com.example.ricky_backend_final.repository.Accelerometer_data_repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class Accelerometer_data_service {

    private final Accelerometer_data_repository accelRepo;

    public Accelerometer_data_service(Accelerometer_data_repository accelRepo) {
        this.accelRepo = accelRepo;
    }

    public Accelerometer_data_class saveData(Accelerometer_data_class data) { // <-- Updated class name
        return accelRepo.save(data);
    }

    public List<Accelerometer_data_class> getAll() { // <-- Updated class name
        return accelRepo.findAll();
    }

    public void delete(Accelerometer_data_class data) { // <-- Updated class name
        accelRepo.delete(data);
    }

    public List<Accelerometer_data_class> getByDriverId(String driverId) { // <-- Updated class name
        return accelRepo.findAllByDriverId(driverId);
    }

    public List<Accelerometer_data_class> getMlData(String driverId) { // <-- Updated class name
        return accelRepo.getMlData(driverId);
    }

    @Transactional
    public void saveAll(List<Accelerometer_data_class> dataList) { // <-- Updated class name
        accelRepo.saveAll(dataList);
    }
}
