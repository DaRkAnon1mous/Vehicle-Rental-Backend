package in.booking.main.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import in.booking.main.dto.BookingRequest;
import in.booking.main.dto.BookingResponse;
import in.booking.main.entity.Booking;
import in.booking.main.exception.UnauthorizedAccessException;
import in.booking.main.service.BookingService;
import in.booking.main.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private AuthUtil authUtil;

    // 1. Create Booking
    @PostMapping(value = "/user", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BookingResponse> createBooking(
            @RequestPart("request") BookingRequest request,
            @RequestPart("govtIdImage") MultipartFile govtIdImage,
            @RequestPart("drivingLicenseImage") MultipartFile drivingLicenseImage,
            HttpServletRequest httpReq) {
        Long userId = authUtil.getUserIdFromToken(httpReq);
        Booking booking = bookingService.createBooking(request, userId, govtIdImage, drivingLicenseImage);
        logger.info("Booking created for userId={}", userId);
        return ResponseEntity.ok(mapToResponse(booking));
    }


    // 2. Get Booking by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id, HttpServletRequest req) {
        String role = authUtil.getRoleFromToken(req);
        Long userId = authUtil.getUserIdFromToken(req);
        Booking booking = bookingService.getBookingById(id);

        if (!"ADMIN".equals(role) && !booking.getUserId().equals(userId)) {
            logger.warn("Unauthorized access attempt by userId={} to bookingId={}", userId, id);
            throw new UnauthorizedAccessException("Access denied to booking");
        }

        return ResponseEntity.ok(mapToResponse(booking));
    }

    // 3. Get All Bookings (Admin only)
    @GetMapping("/admin/all")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        List<BookingResponse> list = bookingService.getAllBookings().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // 4. Get Bookings by User
    @GetMapping("/user/all")
    public ResponseEntity<List<BookingResponse>> getUserBookings(HttpServletRequest req) {
        Long userId = authUtil.getUserIdFromToken(req);
        List<BookingResponse> list = bookingService.getBookingsByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    // 5. Cancel Booking
    @PutMapping("/cancel/{id}")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id, HttpServletRequest req) {
        String role = authUtil.getRoleFromToken(req);
        Long userId = authUtil.getUserIdFromToken(req);
        boolean isAdmin = "ADMIN".equals(role);

        Booking cancelled = bookingService.cancelBooking(id, userId, isAdmin);
        logger.info("Booking {} cancelled by user {}", id, userId);
        return ResponseEntity.ok(mapToResponse(cancelled));
    }

    // 6. Confirm Payment (Admin only)
    @PutMapping("/confirm-payment/{id}")
    public ResponseEntity<BookingResponse> confirmPayment(@PathVariable Long id) {
        Booking confirmed = bookingService.confirmPayment(id);
        logger.info("Payment confirmed for booking {}", id);
        return ResponseEntity.ok(mapToResponse(confirmed));
    }

    // Helper method to convert Booking to BookingResponse
    private BookingResponse mapToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setUserId(booking.getUserId());
        response.setVehicleId(booking.getVehicleId());
        response.setBookingDate(booking.getBookingDate());
        response.setStartDate(booking.getStartDate());
        response.setEndDate(booking.getEndDate());
        response.setAmount(booking.getAmount());
        response.setStatus(booking.getStatus());
        response.setPaymentDone(booking.isPaymentDone());
        response.setPhoneNo(booking.getPhoneNo());
        // NEW: set image URLs
        response.setGovtIdImage(booking.getGovtIdImage());
        response.setDrivingLicenseImage(booking.getDrivingLicenseImage());
        return response;
    }
}