package in.vehicle.main.service;

import java.util.List;
//import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.vehicle.main.entity.Vehicles;
import in.vehicle.main.repository.VehicleRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(VehicleServiceImpl.class);

    @Override
    public Vehicles addVehicle(Vehicles vehicle) {
    	logger.info("Adding new vehicle: {}", vehicle);
    	Vehicles savedVehicle = vehicleRepository.save(vehicle);
        logger.info("Vehicle saved with id: {}", savedVehicle.getId());
        return savedVehicle;
    }

    @Override
    public Vehicles updateVehicle(Long id, Vehicles updatedVehicle) {
    	logger.info("Updating vehicle with id: {}", id);
    	
        Vehicles vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Vehicle not found with ID: {}", id);
                    return new RuntimeException("Vehicle not found with ID: " + id);
                });

        vehicle.setBrand(updatedVehicle.getBrand());
        vehicle.setModel(updatedVehicle.getModel());
        vehicle.setType(updatedVehicle.getType());
        vehicle.setDescription(updatedVehicle.getDescription());
        vehicle.setPricePerDay(updatedVehicle.getPricePerDay());
        vehicle.setAvailable(updatedVehicle.getAvailable());
        vehicle.setLocation(updatedVehicle.getLocation());

        Vehicles updated = vehicleRepository.save(vehicle);
        
        logger.info("Vehicle updated with id: {}", updated.getId());
        
        return updated;
    }

    @Override
    public void deleteVehicle(Long id) {
    	logger.info("Deleting vehicle with id: {}", id);
        if (!vehicleRepository.existsById(id)) {
            logger.error("Vehicle not found with ID: {}", id);
            throw new RuntimeException("Vehicle not found with ID: " + id);
        }
        vehicleRepository.deleteById(id);
        logger.info("Vehicle deleted with id: {}", id);
    }

    @Override
    public Vehicles getVehicleById(Long id) {
    	logger.info("Fetching vehicle with id: {}", id);
        Vehicles vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Vehicle not found with ID: {}", id);
                    return new RuntimeException("Vehicle not found with ID: " + id);
                });
        logger.info("Vehicle found: {}", vehicle);
        return vehicle;
    }

    @Override
    public List<Vehicles> getAllVehicles() {
    	logger.info("Fetching all vehicles");
        List<Vehicles> vehicles = vehicleRepository.findAll();
        logger.info("Total vehicles found: {}", vehicles.size());
        return vehicles;
    }
}