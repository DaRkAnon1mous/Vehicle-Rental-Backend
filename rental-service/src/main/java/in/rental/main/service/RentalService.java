package in.rental.main.service;

import java.time.LocalDate;
import java.util.List;

import in.rental.main.entity.Rental;

public interface RentalService {
//    Rental addRental(Rental rental);
	Rental createRentalForRenter(Long vehicleId, Long userId, LocalDate rentalStart, LocalDate rentalEnd);
    Rental updateRental(Long id, Rental rental);
    void deleteRental(Long id);
    Rental getRentalById(Long id);
    List<Rental> getAllRentals();
	
}