package in.payment.main.controller;


import com.fasterxml.jackson.databind.ObjectMapper;

import in.payment.main.dto.PaymentRequest;
import in.payment.main.dto.PaymentResponse;
import in.payment.main.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(in.payment.main.controller.PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean PaymentService paymentService;

    PaymentRequest paymentRequest;
    PaymentResponse paymentResponse;
    ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        paymentRequest = new PaymentRequest();
        paymentRequest.setBookingId(1L);

        paymentResponse = new PaymentResponse();
        paymentResponse.setId(10L);
        paymentResponse.setUserId(2L);
        paymentResponse.setBookingId(1L);
        paymentResponse.setAmount(1000.0);
        paymentResponse.setStatus("PENDING");
        paymentResponse.setPaymentDate(LocalDateTime.now());
        paymentResponse.setRazorpayOrderId("order_123");
    }

    void setAuthPrincipal(Long principal) {
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createPayment_success() throws Exception {
        setAuthPrincipal(2L);
        when(paymentService.createPayment(any(PaymentRequest.class), eq(2L), any(HttpServletRequest.class))).thenReturn(paymentResponse);

        mockMvc.perform(post("/api/payments/create")
                .content(objectMapper.writeValueAsString(paymentRequest))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.bookingId").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getPaymentById_success() throws Exception {
        when(paymentService.getPaymentById(10L)).thenReturn(paymentResponse);

        mockMvc.perform(get("/api/payments/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L));
    }

    @Test
    void verifyPayment_success() throws Exception {
        when(paymentService.verifyPayment(eq(10L), eq("payid_123"), eq("sig_abc"), any(HttpServletRequest.class)))
                .thenReturn(paymentResponse);

        mockMvc.perform(put("/api/payments/verifypayment/10")
                .param("payment_id", "payid_123")
                .param("signature", "sig_abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L));
    }
}