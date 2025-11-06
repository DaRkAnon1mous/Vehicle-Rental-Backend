package in.vehicle.main.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.vehicle.main.entity.Vehicles;
import in.vehicle.main.service.VehicleService;
import in.vehicle.main.util.JwtTokenUtil;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VehicleController.class)
@AutoConfigureMockMvc(addFilters = false)
class VehicleControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean JwtTokenUtil jwtTokenUtil;
    @MockBean VehicleService vehicleService;

    Vehicles vehicle;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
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

    String validAuthHeader = "Bearer valid.jwt.token";
    String adminAuthHeader = "Bearer admin.jwt.token";
    String otherUserAuthHeader = "Bearer other.jwt.token";

    // --- Add Vehicle ---
    @Test
    void addVehicle_success() throws Exception {
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.addVehicle(any(Vehicles.class))).thenReturn(vehicle);

        mockMvc.perform(post("/api/vehicles/add")
                .header("Authorization", validAuthHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void addVehicle_unauthorized_whenNoToken() throws Exception {
        mockMvc.perform(post("/api/vehicles/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addVehicle_unauthorized_whenTokenInvalid() throws Exception {
        when(jwtTokenUtil.extractUserId("invalid.jwt.token")).thenThrow(new RuntimeException("bad token"));
        when(jwtTokenUtil.extractUserRole("invalid.jwt.token")).thenThrow(new RuntimeException("bad token"));

        mockMvc.perform(post("/api/vehicles/add")
                .header("Authorization", "Bearer invalid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isUnauthorized());
    }

    // --- Get All Vehicles ---
    @Test
    void getAllVehicles_success() throws Exception {
        when(vehicleService.getAllVehicles()).thenReturn(Collections.singletonList(vehicle));
        mockMvc.perform(get("/api/vehicles/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    // --- Get Vehicle By Id ---
    @Test
    void getVehicleById_found() throws Exception {
        when(vehicleService.getVehicleById(1L)).thenReturn(vehicle);
        mockMvc.perform(get("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }
    @Test
    void getVehicleById_notFound() throws Exception {
        when(vehicleService.getVehicleById(2L)).thenReturn(null);
        mockMvc.perform(get("/api/vehicles/2"))
                .andExpect(status().isNotFound());
    }

    // --- Update Vehicle ---
    @Test
    void updateVehicle_success_owner() throws Exception {
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(1L)).thenReturn(vehicle);
        when(vehicleService.updateVehicle(eq(1L), any(Vehicles.class))).thenReturn(vehicle);

        Vehicles updateReq = new Vehicles();
        updateReq.setType("Car"); updateReq.setBrand("Tesla"); updateReq.setModel("Model X");
        updateReq.setDescription("Updated"); updateReq.setAvailable(false); updateReq.setPricePerDay(150.0);

        mockMvc.perform(put("/api/vehicles/update/1")
                .header("Authorization", validAuthHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void updateVehicle_unauthorized_whenNoToken() throws Exception {
        mockMvc.perform(put("/api/vehicles/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateVehicle_notfound() throws Exception {
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(2L)).thenReturn(null);

        mockMvc.perform(put("/api/vehicles/update/2")
                .header("Authorization", validAuthHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateVehicle_forbidden_whenNotOwnerOrAdmin() throws Exception {
        // Not owner, not admin
        Vehicles v = new Vehicles();
        v.setOwnerId(99L);
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(1L)).thenReturn(v);

        mockMvc.perform(put("/api/vehicles/update/1")
                .header("Authorization", validAuthHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Not your vehicle"));
    }

    @Test
    void updateVehicle_success_admin() throws Exception {
        Vehicles v = new Vehicles();
        v.setOwnerId(99L);
        when(jwtTokenUtil.extractUserId("admin.jwt.token")).thenReturn(1L);
        when(jwtTokenUtil.extractUserRole("admin.jwt.token")).thenReturn("ADMIN");
        when(vehicleService.getVehicleById(1L)).thenReturn(v);
        when(vehicleService.updateVehicle(eq(1L), any(Vehicles.class))).thenReturn(vehicle);

        mockMvc.perform(put("/api/vehicles/update/1")
                .header("Authorization", adminAuthHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    // --- Delete Vehicle ---
    @Test
    void deleteVehicle_success_owner() throws Exception {
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(1L)).thenReturn(vehicle);
        doNothing().when(vehicleService).deleteVehicle(1L);

        mockMvc.perform(delete("/api/vehicles/delete/1")
                .header("Authorization", validAuthHeader))
                .andExpect(status().isOk())
                .andExpect(content().string("Vehicle deleted successfully"));
    }

    @Test
    void deleteVehicle_success_admin() throws Exception {
        Vehicles v = new Vehicles(); v.setOwnerId(123L);
        when(jwtTokenUtil.extractUserId("admin.jwt.token")).thenReturn(1L);
        when(jwtTokenUtil.extractUserRole("admin.jwt.token")).thenReturn("ADMIN");
        when(vehicleService.getVehicleById(1L)).thenReturn(v);
        doNothing().when(vehicleService).deleteVehicle(1L);

        mockMvc.perform(delete("/api/vehicles/delete/1")
                .header("Authorization", adminAuthHeader))
                .andExpect(status().isOk())
                .andExpect(content().string("Vehicle deleted successfully"));
    }

    @Test
    void deleteVehicle_forbidden_whenNotOwnerOrAdmin() throws Exception {
        Vehicles v = new Vehicles(); v.setOwnerId(999L);
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(1L)).thenReturn(v);

        mockMvc.perform(delete("/api/vehicles/delete/1")
                .header("Authorization", validAuthHeader))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Not your vehicle"));
    }

    @Test
    void deleteVehicle_notfound() throws Exception {
        when(jwtTokenUtil.extractUserId("valid.jwt.token")).thenReturn(10L);
        when(jwtTokenUtil.extractUserRole("valid.jwt.token")).thenReturn("RENTER");
        when(vehicleService.getVehicleById(100L)).thenReturn(null);

        mockMvc.perform(delete("/api/vehicles/delete/100")
                .header("Authorization", validAuthHeader))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteVehicle_unauthorized_whenNoToken() throws Exception {
        mockMvc.perform(delete("/api/vehicles/delete/1"))
                .andExpect(status().isUnauthorized());
    }
}
