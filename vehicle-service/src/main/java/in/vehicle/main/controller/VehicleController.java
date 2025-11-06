package in.vehicle.main.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import in.vehicle.main.entity.Vehicles;
import in.vehicle.main.service.VehicleService;
import in.vehicle.main.util.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private VehicleService vehicleService;
    
    private static final Logger logger = LoggerFactory.getLogger(VehicleController.class);

    private static final String UPLOAD_DIR = "uploads/";
    
    // Add a new vehicle
    // only for logged-in user, ownerId set automatically
    @PreAuthorize("hasAuthority('RENTER') or hasAuthority('ADMIN')")
    @PostMapping(value = "/addWithImage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Vehicles> addVehicleWithImage(
            @RequestParam("type") String type,
            @RequestParam("brand") String brand,
            @RequestParam("model") String model,
            @RequestParam("description") String description,
            @RequestParam("pricePerDay") Double pricePerDay,
            @RequestParam("available") Boolean available,
            @RequestParam("location") String location,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) {
        logger.info("Request received to add vehicle with image");

        Long userId = extractUserIdFromToken(request);
        String role = extractUserRoleFromToken(request);

        if (userId == null || role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Save image
        String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            logger.error("Failed to save image file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        String imageUrl = "/uploads/" + filename;

        Vehicles vehicle = new Vehicles();
        vehicle.setType(type);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setDescription(description);
        vehicle.setPricePerDay(pricePerDay);
        vehicle.setAvailable(available);
        vehicle.setLocation(location);
        vehicle.setOwnerId(userId);
        vehicle.setOwnerRole(role);
        vehicle.setImageUrl(imageUrl);

        Vehicles savedVehicle = vehicleService.addVehicle(vehicle);
        logger.info("Vehicle added successfully with ID: {}", savedVehicle.getId());
        return new ResponseEntity<>(savedVehicle, HttpStatus.CREATED);
    }
    

    // Get all vehicles
    @GetMapping("/all")
    public ResponseEntity<List<Vehicles>> getAllVehicles() {
    	logger.info("Request received to fetch all vehicles");
        List<Vehicles> vehicles = vehicleService.getAllVehicles();
        logger.info("Returning {} vehicles", vehicles.size());
        return ResponseEntity.ok(vehicles);
    }

    // Get vehicle by ID
    @GetMapping("/{id}")
    public ResponseEntity<Vehicles> getVehicleById(@PathVariable Long id) {
    	logger.info("Request received to fetch vehicle with ID: {}", id);
        Vehicles vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            logger.warn("Vehicle with ID: {} not found", id);
            return ResponseEntity.notFound().build();
        }
        logger.info("Returning vehicle: {}", vehicle);
        return ResponseEntity.ok(vehicle);
    }

    @PreAuthorize("hasAuthority('RENTER') or hasAuthority('ADMIN')")
    @PutMapping(value = "/updateWithImage/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateVehicleWithImage(
            @PathVariable Long id,
            @RequestParam("type") String type,
            @RequestParam("brand") String brand,
            @RequestParam("model") String model,
            @RequestParam("description") String description,
            @RequestParam("pricePerDay") Double pricePerDay,
            @RequestParam("available") Boolean available,
            @RequestParam("location") String location,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request
    ) {
        logger.info("Request received to update vehicle with image, ID: {}", id);

        Long userId = extractUserIdFromToken(request);
        String role = extractUserRoleFromToken(request);

        if (userId == null || role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Vehicles existingVehicle = vehicleService.getVehicleById(id);
        if (existingVehicle == null) {
            return ResponseEntity.notFound().build();
        }

        // Owner or admin can update
        if (!existingVehicle.getOwnerId().equals(userId) && !role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your vehicle");
        }

        // Update fields
        existingVehicle.setType(type);
        existingVehicle.setBrand(brand);
        existingVehicle.setModel(model);
        existingVehicle.setDescription(description);
        existingVehicle.setPricePerDay(pricePerDay);
        existingVehicle.setAvailable(available);
        existingVehicle.setLocation(location);

        // Handle optional new image
        if (file != null && !file.isEmpty()) {
            String filename = UUID.randomUUID() + "-" + file.getOriginalFilename();
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                Files.createDirectories(uploadPath);
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                existingVehicle.setImageUrl("/uploads/" + filename);
            } catch (IOException e) {
                logger.error("Failed to save image file during update", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }

        Vehicles updated = vehicleService.updateVehicle(id, existingVehicle);
        return ResponseEntity.ok(updated);
    }

    // ✅ Only RENTER or ADMIN can delete
    @PreAuthorize("hasAuthority('RENTER') or hasAuthority('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteVehicle(@PathVariable Long id, HttpServletRequest request) {
        logger.info("Request received to delete vehicle with ID: {}", id);

        Long userId = extractUserIdFromToken(request);
        String role = extractUserRoleFromToken(request);

        if (userId == null || role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Vehicles vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            return ResponseEntity.notFound().build();
        }

        // ✅ Only owner can delete unless ADMIN
        if (!vehicle.getOwnerId().equals(userId) && !role.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your vehicle");
        }

        vehicleService.deleteVehicle(id);
        return ResponseEntity.ok("Vehicle deleted successfully");
    }

    // ✅ Helper method to extract userId from JWT token
    private Long extractUserIdFromToken(HttpServletRequest request) {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                return jwtTokenUtil.extractUserId(token);
            } catch (Exception e) {
                logger.error("Failed to extract userId from token", e);
            }
        }
        return null;
    }

    // ✅ NEW: Helper to extract role from JWT token
    private String extractUserRoleFromToken(HttpServletRequest request) {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                return jwtTokenUtil.extractUserRole(token); // You must have this method
            } catch (Exception e) {
                logger.error("Failed to extract role from token", e);
            }
        }
        return null;
    }
}
