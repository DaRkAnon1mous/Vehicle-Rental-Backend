package in.booking.main.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.booking.main.dto.BookingRequest;
import in.booking.main.entity.Booking;
import in.booking.main.entity.BookingStatus;
import in.booking.main.service.BookingService;
import in.booking.main.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    BookingService bookingService;

    @MockBean
    AuthUtil authUtil;

    Booking booking;
    BookingRequest bookingRequest;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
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

        bookingRequest = new BookingRequest();
        bookingRequest.setVehicleId(3L);
        bookingRequest.setStartDate(LocalDate.of(2025, 1, 5));
        bookingRequest.setEndDate(LocalDate.of(2025, 1, 7));
        bookingRequest.setAmount(200.0);
    }

    @Test
    void createBooking_success() throws Exception {
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(2L);

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                objectMapper.writeValueAsBytes(bookingRequest)
        );

        MockMultipartFile govtIdImage = new MockMultipartFile(
                "govtIdImage",
                "govtid.png",
                "image/png",
                "dummy-govt-id-image".getBytes()
        );

        MockMultipartFile drivingLicenseImage = new MockMultipartFile(
                "drivingLicenseImage",
                "license.png",
                "image/png",
                "dummy-license-image".getBytes()
        );

        given(bookingService.createBooking(any(BookingRequest.class), eq(2L), any(MultipartFile.class), any(MultipartFile.class)))
                .willReturn(booking);

        mockMvc.perform(multipart("/api/bookings/user")
                        .file(requestPart)
                        .file(govtIdImage)
                        .file(drivingLicenseImage)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.userId", is(2)))
                .andExpect(jsonPath("$.vehicleId", is(3)));
    }

    @Test
    void getBookingById_success_admin() throws Exception {
        given(authUtil.getRoleFromToken(any(HttpServletRequest.class))).willReturn("ADMIN");
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(99L);
        given(bookingService.getBookingById(1L)).willReturn(booking);

        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    void getBookingById_success_self() throws Exception {
        given(authUtil.getRoleFromToken(any(HttpServletRequest.class))).willReturn("USER");
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(2L);
        given(bookingService.getBookingById(1L)).willReturn(booking);

        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    void getBookingById_unauthorized() throws Exception {
        given(authUtil.getRoleFromToken(any(HttpServletRequest.class))).willReturn("USER");
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(42L);
        given(bookingService.getBookingById(1L)).willReturn(booking);

        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getAllBookings_admin() throws Exception {
        Booking booking2 = new Booking();
        booking2.setId(2L);
        booking2.setUserId(99L);
        booking2.setVehicleId(6L);
        booking2.setBookingDate(LocalDate.of(2025, 1, 1));
        booking2.setStartDate(LocalDate.of(2025, 1, 10));
        booking2.setEndDate(LocalDate.of(2025, 1, 12));
        booking2.setAmount(500.0);
        booking2.setStatus(BookingStatus.CONFIRMED);
        booking2.setPaymentDone(true);

        List<Booking> all = Arrays.asList(booking, booking2);
        given(bookingService.getAllBookings()).willReturn(all);

        mockMvc.perform(get("/api/bookings/admin/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[1].id", is(2)));
    }

    @Test
    void getUserBookings_success() throws Exception {
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(2L);
        given(bookingService.getBookingsByUserId(2L)).willReturn(Collections.singletonList(booking));

        // Updated endpoint to /user/all as per controller code
        mockMvc.perform(get("/api/bookings/user/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId", is(2)));
    }

    @Test
    void cancelBooking_success_admin() throws Exception {
        given(authUtil.getRoleFromToken(any(HttpServletRequest.class))).willReturn("ADMIN");
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(99L);
        given(bookingService.cancelBooking(1L, 99L, true)).willReturn(booking);

        mockMvc.perform(put("/api/bookings/cancel/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    void cancelBooking_success_self() throws Exception {
        given(authUtil.getRoleFromToken(any(HttpServletRequest.class))).willReturn("USER");
        given(authUtil.getUserIdFromToken(any(HttpServletRequest.class))).willReturn(2L);
        given(bookingService.cancelBooking(1L, 2L, false)).willReturn(booking);

        mockMvc.perform(put("/api/bookings/cancel/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    void confirmPayment_admin() throws Exception {
        given(bookingService.confirmPayment(1L)).willReturn(booking);

        mockMvc.perform(put("/api/bookings/admin/confirm-payment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }
}