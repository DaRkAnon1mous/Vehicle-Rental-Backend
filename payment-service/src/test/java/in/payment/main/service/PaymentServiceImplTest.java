//package in.payment.main.service;
//
//
//import com.razorpay.Order;
//import com.razorpay.Payment;
//import com.razorpay.RazorpayClient;
//
//import in.payment.main.dto.PaymentRequest;
//import in.payment.main.dto.PaymentResponse;
//import in.payment.main.entity.BookingResponse;
//import in.payment.main.entity.PaymentStatus;
//import in.payment.main.repository.PaymentRepository;
//import jakarta.servlet.http.HttpServletRequest;
//
//import org.json.JSONObject;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//import org.springframework.http.*;
//import org.springframework.web.client.RestTemplate;
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.Collections;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class PaymentServiceImplTest {
//
//    @Mock PaymentRepository paymentRepository;
//    @Mock RazorpayClient razorpayClient;
//    @Mock RestTemplate restTemplate;
//
//    @InjectMocks PaymentServiceImpl paymentService;
//
//    Payment payment;
//    PaymentRequest paymentRequest;
//    PaymentResponse paymentResponse;
//    BookingResponse bookingResponse;
//
//    @BeforeEach
//    void setUp() throws Exception {
//        MockitoAnnotations.openMocks(this);
//
//        payment = new Payment();
//        payment.setId(10L);
//        payment.setUserId(2L);
//        payment.setBookingId(1L);
//        payment.setAmount(1000.0);
//        payment.setPaymentStatus(PaymentStatus.PENDING);
//        payment.setPaymentDate(LocalDateTime.now());
//        payment.setRazorpayOrderId("order_123");
//
//        paymentRequest = new PaymentRequest();
//        paymentRequest.setBookingId(1L);
//
//        bookingResponse = new BookingResponse();
//        bookingResponse.setId(1L);
//        bookingResponse.setUserId(2L);
//        bookingResponse.setAmount(1000.0);
//
//        // Set required fields for PaymentServiceImpl
//        paymentService.razorpayClient = razorpayClient;
//        paymentService.bookingServiceUrl = "http://booking-service";
//        paymentService.razorpaySecret = "secret";
//        paymentService.restTemplate = restTemplate;
//    }
//
//    @Test
//    void createPayment_success() throws Exception {
//        HttpServletRequest req = mock(HttpServletRequest.class);
//        when(req.getHeader("Authorization")).thenReturn("Bearer token");
//        HttpHeaders headers = new HttpHeaders();
//        headers.set("Authorization", "Bearer token");
//
//        ResponseEntity<BookingResponse> bookingEntity = new ResponseEntity<>(bookingResponse, HttpStatus.OK);
//        when(restTemplate.exchange(
//                anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(BookingResponse.class))
//        ).thenReturn(bookingEntity);
//
//        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
//
//        Order order = mock(Order.class);
//        when(order.get("id")).thenReturn("order_123");
//        when(razorpayClient.orders).thenReturn(mock(com.razorpay.OrderClient.class));
//        when(razorpayClient.orders.create(any(JSONObject.class))).thenReturn(order);
//
//        PaymentResponse response = paymentService.createPayment(paymentRequest, 2L, req);
//        assertEquals(10L, response.getId());
//        assertEquals("order_123", response.getRazorpayOrderId());
//    }
//
//    @Test
//    void createPayment_bookingNotFound_throws() {
//        HttpServletRequest req = mock(HttpServletRequest.class);
//        when(req.getHeader("Authorization")).thenReturn("Bearer token");
//        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(BookingResponse.class)))
//                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));
//        Exception ex = assertThrows(RuntimeException.class, () -> paymentService.createPayment(paymentRequest, 2L, req));
//        assertTrue(ex.getMessage().contains("Booking not found"));
//    }
//
//    @Test
//    void getPaymentById_found() {
//        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
//        PaymentResponse res = paymentService.getPaymentById(10L);
//        assertEquals(10L, res.getId());
//    }
//
//    @Test
//    void getPaymentById_notFound_throws() {
//        when(paymentRepository.findById(22L)).thenReturn(Optional.empty());
//        assertThrows(ResourceNotFoundException.class, () -> paymentService.getPaymentById(22L));
//    }
//
//    @Test
//    void verifyPayment_success() {
//        HttpServletRequest req = mock(HttpServletRequest.class);
//        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
//        try (MockedStatic<RazorpayUtil> razorpayUtil = Mockito.mockStatic(RazorpayUtil.class)) {
//            razorpayUtil.when(() -> RazorpayUtil.isSignatureValid(anyString(), anyString(), anyString(), anyString()))
//                    .thenReturn(true);
//            when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
//            doNothing().when(restTemplate).exchange(anyString(), eq(HttpMethod.PUT), any(HttpEntity.class), eq(Void.class));
//            PaymentResponse res = paymentService.verifyPayment(10L, "payid123", "sigABC", req);
//            assertEquals(10L, res.getId());
//        }
//    }
//
//    @Test
//    void verifyPayment_invalidSignature_throws() {
//        HttpServletRequest req = mock(HttpServletRequest.class);
//        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
//        try (MockedStatic<RazorpayUtil> razorpayUtil = Mockito.mockStatic(RazorpayUtil.class)) {
//            razorpayUtil.when(() -> RazorpayUtil.isSignatureValid(anyString(), anyString(), anyString(), anyString()))
//                    .thenReturn(false);
//            Exception ex = assertThrows(RuntimeException.class, () ->
//                    paymentService.verifyPayment(10L, "payid123", "sigBAD", req));
//            assertTrue(ex.getMessage().contains("Payment verification failed"));
//        }
//    }
//}