package in.rental.main.controller;

import java.util.List;

import in.rental.main.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import in.rental.main.entity.Rental;
import in.rental.main.entity.RentalStatus;
import in.rental.main.service.RentalService;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    @Autowired
    private AuthUtil authUtil;

    private static final Logger logger = LoggerFactory.getLogger(RentalController.class);

//    @PostMapping
//    public ResponseEntity<?> addRental(@RequestBody Rental rental, HttpServletRequest request) {
//        String role = authUtil.getUserRoleFromRequest(request);
//        Long userId = authUtil.getUserIdFromRequest(request);
//
//        // Only renters and admins can create rentals
//        if (!(role.equals("RENTER") || role.equals("ADMIN"))) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only RENTER or ADMIN can create rentals.");
//        }
//
//        try {
//            Rental createdRental = rentalService.createRentalWithOwnershipAndCalculatedCost(
//                rental.getVehicleId(),
//                userId,
//                role,
//                rental.getRentalStart(),
//                rental.getRentalEnd()
//            );
//            return ResponseEntity.status(HttpStatus.CREATED).body(createdRental);
//        } catch (RuntimeException ex) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
//        }
//    }

    
    @PostMapping
    public ResponseEntity<?> addRental(@RequestBody Rental rental, HttpServletRequest request) {
        String role = authUtil.getUserRoleFromRequest(request);
        Long userId = authUtil.getUserIdFromRequest(request);

        // Only RENTERS can start a rental period for their vehicle
        if (!"RENTER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only RENTERS and ADMIN can start rentals.");
        }

        try {
            Rental createdRental = rentalService.createRentalForRenter(
                rental.getVehicleId(),
                userId,
                rental.getRentalStart(),
                rental.getRentalEnd()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRental);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Rental> getRentalById(@PathVariable Long id) {
        logger.info("Fetching rental by ID={}", id);
        Rental rental = rentalService.getRentalById(id);
        return ResponseEntity.ok(rental);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllRentals(HttpServletRequest request) {
    	String role = authUtil.getUserRoleFromRequest(request);
    	if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only ADMIN can get all rentals.");
        }


        List<Rental> rentals = rentalService.getAllRentals();
        return ResponseEntity.ok(rentals);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRental(@PathVariable Long id, @RequestBody Rental updatedRental, HttpServletRequest request) {
        if (!authUtil.isRenterOrAdmin(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Long renterId = authUtil.getUserIdFromRequest(request);
        Rental existingRental = rentalService.getRentalById(id);

        if (existingRental == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found");
        }

        if (!existingRental.getRenterId().equals(renterId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your rental");
        }

        existingRental.setVehicleId(updatedRental.getVehicleId());
        existingRental.setRentalStart(updatedRental.getRentalStart());
        existingRental.setRentalEnd(updatedRental.getRentalEnd());
        existingRental.setStatus(updatedRental.getStatus());

        Rental updated = rentalService.updateRental(id, existingRental);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRental(@PathVariable Long id, HttpServletRequest request) {
        if (!authUtil.isRenterOrAdmin(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Long renterId = authUtil.getUserIdFromRequest(request);
        Rental rental = rentalService.getRentalById(id);

        if (rental == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Rental not found");
        }

        if (!rental.getRenterId().equals(renterId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your rental");
        }

        rentalService.deleteRental(id);
        return ResponseEntity.ok("Rental deleted successfully");
    }
}
