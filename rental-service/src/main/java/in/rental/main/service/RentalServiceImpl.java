package in.rental.main.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import in.rental.main.dto.VehicleDTO;
import in.rental.main.entity.Rental;
import in.rental.main.entity.RentalStatus;
import in.rental.main.repository.RentalRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class RentalServiceImpl implements RentalService {

    @Autowired
    private RentalRepository rentalRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private static final Logger logger = LoggerFactory.getLogger(RentalServiceImpl.class);

//    @Override
//    public Rental addRental(Rental rental) {
//        rental.setStatus(RentalStatus.PENDING);
//        logger.info("Saving new rental for vehicleId={}, renterId={}", rental.getVehicleId(), rental.getRenterId());
//        Rental saved = rentalRepository.save(rental);
//        logger.info("Rental saved with ID={}", saved.getId());
//        return saved;
//    }

    @Override
    public Rental createRentalForRenter(
            Long vehicleId, Long userId, LocalDate rentalStart, LocalDate rentalEnd) {

        // Fetch vehicle details
        ResponseEntity<VehicleDTO> response = restTemplate.getForEntity(
            "http://VEHICLE-SERVICE/api/vehicles/" + vehicleId,
            VehicleDTO.class
        );
        VehicleDTO vehicle = response.getBody();
        if (vehicle == null) throw new RuntimeException("Vehicle not found.");

        // Check ownership
        if (!vehicle.getOwnerId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You do not own this vehicle.");
        }

        // Prepare new rental
        Rental rental = new Rental();
        rental.setVehicleId(vehicleId);
        rental.setRenterId(userId); // Set here!
        rental.setRentalStart(rentalStart);
        rental.setRentalEnd(rentalEnd);
        rental.setStatus(RentalStatus.PENDING);
        rental.setPricePerDay(vehicle.getPricePerDay());

        return rentalRepository.save(rental);
    }
    
    @Override
    public Rental updateRental(Long id, Rental updatedRental) {
        logger.info("Attempting to update rental ID={}", id);
        Rental rental = rentalRepository.findById(id)
            .orElseThrow(() -> {
                logger.error("Rental not found for ID={}", id);
                return new RuntimeException("Rental not found with ID: " + id);
            });

        rental.setVehicleId(updatedRental.getVehicleId());
        rental.setRentalStart(updatedRental.getRentalStart());
        rental.setRentalEnd(updatedRental.getRentalEnd());
        rental.setStatus(updatedRental.getStatus());

        Rental saved = rentalRepository.save(rental);
        logger.info("Rental updated successfully with ID={}", saved.getId());
        return saved;
    }

    @Override
    public void deleteRental(Long id) {
        logger.info("Attempting to delete rental ID={}", id);
        if (!rentalRepository.existsById(id)) {
            logger.error("Rental not found for deletion, ID={}", id);
            throw new RuntimeException("Rental not found with ID: " + id);
        }
        rentalRepository.deleteById(id);
        logger.info("Rental deleted successfully, ID={}", id);
    }

    @Override
    public Rental getRentalById(Long id) {
        logger.info("Fetching rental by ID={}", id);
        return rentalRepository.findById(id)
            .orElseThrow(() -> {
                logger.error("Rental not found, ID={}", id);
                return new RuntimeException("Rental not found with ID: " + id);
            });
    }

    @Override
    public List<Rental> getAllRentals() {
        logger.info("Fetching all rentals");
        return rentalRepository.findAll();
    }
    
//    @Override
//    public boolean isVehicleOwnedByUser(Long vehicleId, Long userId) {
//        try {
//            ResponseEntity<VehicleDTO> response = restTemplate.getForEntity(
//                    "http://VEHICLE-SERVICE/api/vehicles/" + vehicleId,
//                    VehicleDTO.class
//            );
//            VehicleDTO vehicle = response.getBody();
//            return vehicle != null && vehicle.getOwnerId().equals(userId); 
//        } catch (Exception e) {
//            logger.warn("Vehicle ownership verification failed for vehicleId: {}", vehicleId);
//            return false;
//        }
//    }
    
    
}
