package in.vehicle.main.service;

import java.util.List;
//import java.util.Optional;

import in.vehicle.main.entity.Vehicles;

public interface VehicleService {
    Vehicles addVehicle(Vehicles vehicle); // add the new vehicles
    Vehicles updateVehicle(Long id, Vehicles vehicle); // update the vehicles
    void deleteVehicle(Long id); // delete the vehicles
    List<Vehicles> getAllVehicles(); // getAll vehicles
    Vehicles getVehicleById(Long id); //get vehicles id
}