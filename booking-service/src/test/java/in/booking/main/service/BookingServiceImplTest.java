package in.booking.main.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.client.RestTemplate;

import in.booking.main.dto.BookingRequest;
import in.booking.main.dto.VehicleDTO;
import in.booking.main.entity.Booking;
import in.booking.main.entity.BookingStatus;
import in.booking.main.exception.ResourceNotFoundException;
import in.booking.main.exception.UnauthorizedAccessException;
import in.booking.main.repository.BookingRepository;
import jakarta.validation.ValidationException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    @Mock
    BookingRepository bookingRepository;

    @Mock
    RestTemplate restTemplate;

    @InjectMocks
    BookingServiceImpl bookingService;

    Booking booking;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        booking = new Booking();
        booking.setId(1L);
        booking.setUserId(2L);
        booking.setVehicleId(3L);
        booking.setBookingDate(LocalDate.of(2025, 1, 1));
        booking.setStartDate(LocalDate.of(2025, 1, 5));
        booking.setEndDate(LocalDate.of(2025, 1, 7));
        booking.setAmount(200.0);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentDone(false);
    }

    @Test
    void createBooking_success() throws Exception {
        VehicleDTO vehicle = new VehicleDTO();
        vehicle.setId(3L);
        vehicle.setOwnerId(2L);
        vehicle.setOwnerRole("RENTER");
        vehicle.setPricePerDay(100.0);

        BookingRequest req = new BookingRequest();
        req.setVehicleId(3L);
        req.setStartDate(LocalDate.of(2025, 1, 5));
        req.setEndDate(LocalDate.of(2025, 1, 7));

        MockMultipartFile govtIdImage = new MockMultipartFile(
                "govtIdImage", "govtid.png", "image/png", "dummy-govt-id-image".getBytes()
        );
        MockMultipartFile drivingLicenseImage = new MockMultipartFile(
                "drivingLicenseImage", "license.png", "image/png", "dummy-license-image".getBytes()
        );

        // mock file saving (simulate the private method by not throwing)
        BookingServiceImpl spyService = Mockito.spy(bookingService);
        doReturn("/uploads/bookings/govtid.png").when(spyService).saveImageFile(eq(govtIdImage), anyString());
        doReturn("/uploads/bookings/license.png").when(spyService).saveImageFile(eq(drivingLicenseImage), anyString());

        when(restTemplate.getForObject(anyString(), eq(VehicleDTO.class))).thenReturn(vehicle);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        Booking result = spyService.createBooking(req, 2L, govtIdImage, drivingLicenseImage);

        assertEquals(1L, result.getId());
        assertEquals(200.0, result.getAmount());
    }

    @Test
    void createBooking_vehicleNotFound_throws() throws Exception {
        BookingRequest req = new BookingRequest();
        req.setVehicleId(99L);

        MockMultipartFile govtIdImage = new MockMultipartFile(
                "govtIdImage", "govtid.png", "image/png", "dummy-govt-id-image".getBytes()
        );
        MockMultipartFile drivingLicenseImage = new MockMultipartFile(
                "drivingLicenseImage", "license.png", "image/png", "dummy-license-image".getBytes()
        );

        when(restTemplate.getForObject(anyString(), eq(VehicleDTO.class))).thenReturn(null);

        BookingServiceImpl spyService = Mockito.spy(bookingService);
        doReturn("/uploads/bookings/govtid.png").when(spyService).saveImageFile(eq(govtIdImage), anyString());
        doReturn("/uploads/bookings/license.png").when(spyService).saveImageFile(eq(drivingLicenseImage), anyString());

        assertThrows(ResourceNotFoundException.class, () -> spyService.createBooking(req, 2L, govtIdImage, drivingLicenseImage));
    }

    @Test
    void createBooking_ownerRoleWrong_throws() throws Exception {
        VehicleDTO vehicle = new VehicleDTO();
        vehicle.setId(3L);
        vehicle.setOwnerId(2L);
        vehicle.setOwnerRole("USER");
        vehicle.setPricePerDay(100.0);

        BookingRequest req = new BookingRequest();
        req.setVehicleId(3L);
        req.setStartDate(LocalDate.of(2025, 1, 5));
        req.setEndDate(LocalDate.of(2025, 1, 7));

        MockMultipartFile govtIdImage = new MockMultipartFile(
                "govtIdImage", "govtid.png", "image/png", "dummy-govt-id-image".getBytes()
        );
        MockMultipartFile drivingLicenseImage = new MockMultipartFile(
                "drivingLicenseImage", "license.png", "image/png", "dummy-license-image".getBytes()
        );

        when(restTemplate.getForObject(anyString(), eq(VehicleDTO.class))).thenReturn(vehicle);

        BookingServiceImpl spyService = Mockito.spy(bookingService);
        doReturn("/uploads/bookings/govtid.png").when(spyService).saveImageFile(eq(govtIdImage), anyString());
        doReturn("/uploads/bookings/license.png").when(spyService).saveImageFile(eq(drivingLicenseImage), anyString());

        assertThrows(ValidationException.class, () -> spyService.createBooking(req, 2L, govtIdImage, drivingLicenseImage));
    }

    @Test
    void getBookingById_found() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        Booking found = bookingService.getBookingById(1L);
        assertEquals(1L, found.getId());
    }

    @Test
    void getBookingById_notFound_throws() {
        when(bookingRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> bookingService.getBookingById(2L));
    }

    @Test
    void getBookingsByUserId_success() {
        when(bookingRepository.findByUserId(2L)).thenReturn(Collections.singletonList(booking));
        assertEquals(1, bookingService.getBookingsByUserId(2L).size());
    }

    @Test
    void getAllBookings_success() {
        when(bookingRepository.findAll()).thenReturn(Arrays.asList(booking));
        assertEquals(1, bookingService.getAllBookings().size());
    }

    @Test
    void cancelBooking_success_admin() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        Booking cancelled = bookingService.cancelBooking(1L, 999L, true);
        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelBooking_success_self() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        Booking cancelled = bookingService.cancelBooking(1L, 2L, false);
        assertEquals(BookingStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelBooking_notAuthorized_throws() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        assertThrows(UnauthorizedAccessException.class, () -> bookingService.cancelBooking(1L, 999L, false));
    }

    @Test
    void confirmPayment_success() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        Booking confirmed = bookingService.confirmPayment(1L);
        assertEquals(BookingStatus.CONFIRMED, confirmed.getStatus());
        assertTrue(confirmed.isPaymentDone());
    }
}