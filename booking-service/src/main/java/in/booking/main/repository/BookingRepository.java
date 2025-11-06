package in.booking.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.booking.main.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUserId(Long userId);
}