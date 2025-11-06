package in.vehicle.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import in.vehicle.main.entity.Vehicles;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicles, Long> {
    
}
