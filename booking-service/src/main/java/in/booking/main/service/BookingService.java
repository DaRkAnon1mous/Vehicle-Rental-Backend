package in.booking.main.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import in.booking.main.dto.BookingRequest;
import in.booking.main.entity.Booking;

public interface BookingService {

	Booking createBooking(BookingRequest request, Long userId, MultipartFile govtIdImage, MultipartFile drivingLicenseImage);
    
    Booking getBookingById(Long id);
    
    List<Booking> getBookingsByUserId(Long userId);
    
    List<Booking> getAllBookings();
    
    Booking cancelBooking(Long id, Long userId, boolean isAdmin);
    
    Booking confirmPayment(Long id);

}
