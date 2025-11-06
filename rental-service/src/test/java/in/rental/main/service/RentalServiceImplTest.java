package in.rental.main.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import in.rental.main.dto.VehicleDTO;
import in.rental.main.entity.Rental;
import in.rental.main.entity.RentalStatus;
import in.rental.main.repository.RentalRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RentalServiceImplTest {

    @Mock
    RentalRepository rentalRepository;

    @Mock
    RestTemplate restTemplate;

    @InjectMocks
    RentalServiceImpl rentalService;

    Rental rental;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        rental = new Rental();
        rental.setId(1L);
        rental.setRenterId(10L);
        rental.setVehicleId(20L);
        rental.setRentalStart(LocalDate.of(2025, 1, 1));
        rental.setRentalEnd(LocalDate.of(2025, 1, 2));
        rental.setPricePerDay(100.0);
        rental.setStatus(RentalStatus.PENDING);
    }

    @Test
    void createRentalForRenter_success() {
        VehicleDTO vehicleDTO = new VehicleDTO();
        vehicleDTO.setId(20L);
        vehicleDTO.setOwnerId(10L);
        vehicleDTO.setPricePerDay(100.0);

        when(restTemplate.getForEntity(anyString(), eq(VehicleDTO.class)))
                .thenReturn(ResponseEntity.ok(vehicleDTO));
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        Rental result = rentalService.createRentalForRenter(20L, 10L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 2));
        assertEquals(1L, result.getId());
        assertEquals(RentalStatus.PENDING, result.getStatus());
        assertEquals(100.0, result.getPricePerDay());
    }

    @Test
    void createRentalForRenter_notOwner_throws() {
        VehicleDTO vehicleDTO = new VehicleDTO();
        vehicleDTO.setId(20L);
        vehicleDTO.setOwnerId(99L); // not 10L
        vehicleDTO.setPricePerDay(100.0);

        when(restTemplate.getForEntity(anyString(), eq(VehicleDTO.class)))
                .thenReturn(ResponseEntity.ok(vehicleDTO));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                rentalService.createRentalForRenter(20L, 10L, LocalDate.now(), LocalDate.now().plusDays(1))
        );
        assertTrue(ex.getMessage().contains("Unauthorized"));
    }

    @Test
    void createRentalForRenter_vehicleNotFound_throws() {
        when(restTemplate.getForEntity(anyString(), eq(VehicleDTO.class)))
                .thenReturn(ResponseEntity.ok(null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                rentalService.createRentalForRenter(20L, 10L, LocalDate.now(), LocalDate.now().plusDays(1))
        );
        assertTrue(ex.getMessage().contains("Vehicle not found"));
    }

    @Test
    void updateRental_success() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        Rental updated = new Rental();
        updated.setVehicleId(22L);
        updated.setRentalStart(LocalDate.of(2025, 5, 1));
        updated.setRentalEnd(LocalDate.of(2025, 5, 2));
        updated.setStatus(RentalStatus.CONFIRMED);

        Rental result = rentalService.updateRental(1L, updated);
        assertEquals(22L, result.getVehicleId());
        assertEquals(RentalStatus.CONFIRMED, result.getStatus());
    }

    @Test
    void updateRental_notFound_throws() {
        when(rentalRepository.findById(2L)).thenReturn(Optional.empty());
        Rental updated = new Rental();
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                rentalService.updateRental(2L, updated));
        assertTrue(ex.getMessage().contains("Rental not found"));
    }

    @Test
    void deleteRental_success() {
        when(rentalRepository.existsById(1L)).thenReturn(true);
        doNothing().when(rentalRepository).deleteById(1L);
        assertDoesNotThrow(() -> rentalService.deleteRental(1L));
    }

    @Test
    void deleteRental_notFound_throws() {
        when(rentalRepository.existsById(2L)).thenReturn(false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rentalService.deleteRental(2L));
        assertTrue(ex.getMessage().contains("Rental not found"));
    }

    @Test
    void getRentalById_found() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        Rental found = rentalService.getRentalById(1L);
        assertEquals(1L, found.getId());
    }

    @Test
    void getRentalById_notFound_throws() {
        when(rentalRepository.findById(2L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rentalService.getRentalById(2L));
        assertTrue(ex.getMessage().contains("Rental not found"));
    }

    @Test
    void getAllRentals_success() {
        when(rentalRepository.findAll()).thenReturn(Arrays.asList(rental));
        List<Rental> all = rentalService.getAllRentals();
        assertEquals(1, all.size());
    }
}