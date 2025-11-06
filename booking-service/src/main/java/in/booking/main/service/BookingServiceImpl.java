package in.booking.main.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import in.booking.main.dto.BookingRequest;
import in.booking.main.dto.RentalDTO;
import in.booking.main.dto.VehicleDTO;
import in.booking.main.entity.Booking;
import in.booking.main.entity.BookingStatus;
import in.booking.main.exception.ResourceNotFoundException;
import in.booking.main.exception.UnauthorizedAccessException;
import in.booking.main.repository.BookingRepository;
import jakarta.annotation.PostConstruct;
import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookingServiceImpl implements BookingService {

	@Autowired
    private BookingRepository bookingRepository;
	
	@Autowired
    private RestTemplate restTemplate;
	
	
	private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);

	 @Override
	    public Booking createBooking(BookingRequest request, Long userId, MultipartFile govtIdImage, MultipartFile drivingLicenseImage) {
	        // 1. Fetch vehicle details
	        VehicleDTO vehicle = restTemplate.getForObject(
	                "http://VEHICLE-SERVICE/api/vehicles/" + request.getVehicleId(),
	                VehicleDTO.class);
	        if (vehicle == null) {
	            throw new ResourceNotFoundException("Vehicle not found");
	        }

	        if (!"RENTER".equalsIgnoreCase(vehicle.getOwnerRole()) && !"ADMIN".equalsIgnoreCase(vehicle.getOwnerRole())) {
	            throw new ValidationException("Vehicle must belong to a RENTER or ADMIN for booking.");
	        }
	        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
	        if (days < 1) days = 1;
	        double amount = vehicle.getPricePerDay() * days;

	        // 2. Handle image saving (similar to vehicle images)
	        if (govtIdImage == null || govtIdImage.isEmpty()) throw new ValidationException("Govt ID image required");
	        if (drivingLicenseImage == null || drivingLicenseImage.isEmpty()) throw new ValidationException("Driving License image required");
	        String govtIdImagePath = saveImageFile(govtIdImage, "govtid");
	        String licenseImagePath = saveImageFile(drivingLicenseImage, "license");

	        // 3. Save booking
	        Booking booking = new Booking();
	        booking.setUserId(userId);
	        booking.setVehicleId(request.getVehicleId());
	        booking.setStartDate(request.getStartDate());
	        booking.setEndDate(request.getEndDate());
	        booking.setAmount(amount);
	        booking.setBookingDate(LocalDate.now());
	        booking.setStatus(BookingStatus.PENDING);
	        booking.setPhoneNo(request.getPhoneNo());
	        booking.setPaymentDone(false);

	        booking.setGovtIdImage(govtIdImagePath);
	        booking.setDrivingLicenseImage(licenseImagePath);

	        Booking saved = bookingRepository.save(booking);
	        logger.info("Booking created: {}", saved);
	        return saved;
	    }

	 String saveImageFile(MultipartFile file, String prefix) {
		    try {
		    	String base = System.getProperty("user.dir"); // Project root!
		    	String folder = base + File.separator + "uploads" + File.separator + "bookings";
		    	File dir = new File(folder);
		    	if (!dir.exists()) dir.mkdirs();
		    	String filename = prefix + "-" + System.currentTimeMillis() + "-" + file.getOriginalFilename();
		    	File dest = new File(dir, filename);
		    	logger.info("Saving file to: {}", dest.getAbsolutePath());
		    	file.transferTo(dest);
		    	return "/uploads/bookings/" + filename;
		    } catch (IOException e) {
		        throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
		    }
		}
	
    @Override
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Booking not found for id: {}", id);
                    return new ResourceNotFoundException("Booking not found with id: " + id);
                });
    }

    @Override
    public List<Booking> getBookingsByUserId(Long userId) {
        List<Booking> list = bookingRepository.findByUserId(userId);
        logger.info("Fetched {} bookings for userId={}", list.size(), userId);
        return list;
    }

    @Override
    public List<Booking> getAllBookings() {
        List<Booking> list = bookingRepository.findAll();
        logger.info("Fetched all bookings, count={}", list.size());
        return list;
    }

    @Override
    public Booking cancelBooking(Long id, Long userId, boolean isAdmin) {
        Booking booking = getBookingById(id);

        if (!isAdmin && !booking.getUserId().equals(userId)) {
            logger.warn("User {} not authorized to cancel booking {}", userId, id);
            throw new UnauthorizedAccessException("Unauthorized to cancel this booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking updated = bookingRepository.save(booking);
        logger.info("Booking cancelled: {}", updated);
        return updated;
    }

    @Override
    public Booking confirmPayment(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentDone(true);
        Booking updated = bookingRepository.save(booking);
        logger.info("Booking confirmed and payment marked: {}", updated);
        return updated;
    }
}