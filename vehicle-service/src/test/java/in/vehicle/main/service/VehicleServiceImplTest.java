package in.vehicle.main.service;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import in.vehicle.main.entity.Vehicles;
import in.vehicle.main.repository.VehicleRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehicleServiceImplTest {

    @Mock
    VehicleRepository vehicleRepository;

    @InjectMocks
    VehicleServiceImpl vehicleService;

    Vehicles vehicle;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        vehicle = new Vehicles();
        vehicle.setId(1L);
        vehicle.setType("Car");
        vehicle.setBrand("Tesla");
        vehicle.setModel("Model S");
        vehicle.setDescription("Electric car");
        vehicle.setPricePerDay(100.0);
        vehicle.setAvailable(true);
        vehicle.setOwnerId(10L);
        vehicle.setOwnerRole("RENTER");
    }

    @Test
    void addVehicle_success() {
        when(vehicleRepository.save(any(Vehicles.class))).thenReturn(vehicle);
        Vehicles saved = vehicleService.addVehicle(vehicle);
        assertEquals(vehicle.getId(), saved.getId());
    }

    @Test
    void updateVehicle_success() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicles.class))).thenReturn(vehicle);

        Vehicles updated = new Vehicles();
        updated.setBrand("Ford");
        updated.setModel("Mustang");
        updated.setType("Car");
        updated.setDescription("Gasoline car");
        updated.setPricePerDay(150.0);
        updated.setAvailable(false);

        Vehicles result = vehicleService.updateVehicle(1L, updated);
        assertEquals("Ford", result.getBrand());
        assertEquals("Mustang", result.getModel());
        assertEquals("Gasoline car", result.getDescription());
        assertFalse(result.getAvailable());
        assertEquals(150.0, result.getPricePerDay());
    }

    @Test
    void updateVehicle_notFound_throws() {
        when(vehicleRepository.findById(2L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(RuntimeException.class, () -> vehicleService.updateVehicle(2L, vehicle));
        assertTrue(ex.getMessage().contains("Vehicle not found"));
    }

    @Test
    void deleteVehicle_success() {
        when(vehicleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(vehicleRepository).deleteById(1L);

        assertDoesNotThrow(() -> vehicleService.deleteVehicle(1L));
    }

    @Test
    void deleteVehicle_notFound_throws() {
        when(vehicleRepository.existsById(2L)).thenReturn(false);
        Exception ex = assertThrows(RuntimeException.class, () -> vehicleService.deleteVehicle(2L));
        assertTrue(ex.getMessage().contains("Vehicle not found"));
    }

    @Test
    void getVehicleById_found() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        Vehicles found = vehicleService.getVehicleById(1L);
        assertEquals(1L, found.getId());
    }

    @Test
    void getVehicleById_notFound_throws() {
        when(vehicleRepository.findById(2L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(RuntimeException.class, () -> vehicleService.getVehicleById(2L));
        assertTrue(ex.getMessage().contains("Vehicle not found"));
    }

    @Test
    void getAllVehicles_success() {
        when(vehicleRepository.findAll()).thenReturn(Arrays.asList(vehicle));
        List<Vehicles> all = vehicleService.getAllVehicles();
        assertEquals(1, all.size());
    }
}