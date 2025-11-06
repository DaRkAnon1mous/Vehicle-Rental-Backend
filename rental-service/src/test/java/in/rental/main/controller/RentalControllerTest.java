package in.rental.main.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.rental.main.entity.Rental;
import in.rental.main.entity.RentalStatus;
import in.rental.main.service.RentalService;
import in.rental.main.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RentalController.class)
@AutoConfigureMockMvc(addFilters = false)
class RentalControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    RentalService rentalService;

    @MockBean
    AuthUtil authUtil;

    Rental rental;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        rental = new Rental();
        rental.setId(1L);
        rental.setRenterId(10L);
        rental.setVehicleId(20L);
        rental.setRentalStart(LocalDate.of(2025, 1, 1));
        rental.setRentalEnd(LocalDate.of(2025, 1, 2));
        rental.setPricePerDay(100.0);
        rental.setStatus(RentalStatus.PENDING);
    }

    // --- Add Rental ---
    @Test
    void addRental_success_renter() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("RENTER");
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.createRentalForRenter(eq(20L), eq(10L), any(), any())).willReturn(rental);

        Rental req = new Rental();
        req.setVehicleId(20L);
        req.setRentalStart(LocalDate.of(2025, 1, 1));
        req.setRentalEnd(LocalDate.of(2025, 1, 2));
        String body = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/rentals")
                .content(body)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void addRental_success_admin() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("ADMIN");
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(1L);
        given(rentalService.createRentalForRenter(anyLong(), anyLong(), any(), any())).willReturn(rental);

        Rental req = new Rental();
        req.setVehicleId(20L);
        req.setRentalStart(LocalDate.of(2025, 1, 1));
        req.setRentalEnd(LocalDate.of(2025, 1, 2));
        String body = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/rentals")
                .content(body)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void addRental_forbidden_role() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("USER");
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);

        Rental req = new Rental();
        req.setVehicleId(20L);
        String body = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/rentals")
                .content(body)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Only RENTERS and ADMIN can start rentals."));
    }

    @Test
    void addRental_runtimeException_returnsForbidden() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("RENTER");
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.createRentalForRenter(anyLong(), anyLong(), any(), any())).willThrow(new RuntimeException("Error!"));

        Rental req = new Rental();
        req.setVehicleId(20L);
        String body = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/rentals")
                .content(body)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Error!"));
    }

    // --- Get Rental By Id ---
    @Test
    void getRentalById_success() throws Exception {
        given(rentalService.getRentalById(1L)).willReturn(rental);

        mockMvc.perform(get("/api/rentals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    // --- Get All Rentals ---
    @Test
    void getAllRentals_admin() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("ADMIN");
        given(rentalService.getAllRentals()).willReturn(Collections.singletonList(rental));

        mockMvc.perform(get("/api/rentals/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getAllRentals_forbidden_ifNotAdmin() throws Exception {
        given(authUtil.getUserRoleFromRequest(any(HttpServletRequest.class))).willReturn("RENTER");

        mockMvc.perform(get("/api/rentals/all"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Only ADMIN can get all rentals."));
    }

    // --- Update Rental ---
    @Test
    void updateRental_success() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(rental);
        given(rentalService.updateRental(eq(1L), any(Rental.class))).willReturn(rental);

        Rental req = new Rental();
        req.setVehicleId(20L);
        req.setRentalStart(LocalDate.of(2025, 2, 1));
        req.setRentalEnd(LocalDate.of(2025, 2, 2));
        req.setStatus(RentalStatus.CONFIRMED);

        mockMvc.perform(put("/api/rentals/update/1")
                .content(objectMapper.writeValueAsString(req))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void updateRental_forbidden_whenNotRenterOrAdmin() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(false);

        mockMvc.perform(put("/api/rentals/update/1")
                .content(objectMapper.writeValueAsString(rental))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied"));
    }

    @Test
    void updateRental_notFound() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(null);

        mockMvc.perform(put("/api/rentals/update/1")
                .content(objectMapper.writeValueAsString(rental))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Rental not found"));
    }

    @Test
    void updateRental_forbidden_whenNotOwner() throws Exception {
        Rental notOwned = new Rental();
        notOwned.setRenterId(100L); // not the requester
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(notOwned);

        mockMvc.perform(put("/api/rentals/update/1")
                .content(objectMapper.writeValueAsString(rental))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Not your rental"));
    }

    // --- Delete Rental ---
    @Test
    void deleteRental_success() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(rental);
        doNothing().when(rentalService).deleteRental(1L);

        mockMvc.perform(delete("/api/rentals/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Rental deleted successfully"));
    }

    @Test
    void deleteRental_forbidden_whenNotRenterOrAdmin() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(false);

        mockMvc.perform(delete("/api/rentals/delete/1"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied"));
    }

    @Test
    void deleteRental_notFound() throws Exception {
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(null);

        mockMvc.perform(delete("/api/rentals/delete/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Rental not found"));
    }

    @Test
    void deleteRental_forbidden_whenNotOwner() throws Exception {
        Rental notOwned = new Rental();
        notOwned.setRenterId(100L); // not the requester
        given(authUtil.isRenterOrAdmin(any(HttpServletRequest.class))).willReturn(true);
        given(authUtil.getUserIdFromRequest(any(HttpServletRequest.class))).willReturn(10L);
        given(rentalService.getRentalById(1L)).willReturn(notOwned);

        mockMvc.perform(delete("/api/rentals/delete/1"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Not your rental"));
    }
}
