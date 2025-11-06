package in.payment.main.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import in.payment.main.dto.PaymentRequest;
import in.payment.main.dto.PaymentResponse;
import in.payment.main.entity.BookingResponse;
import in.payment.main.entity.Payment;
import in.payment.main.entity.PaymentStatus;
import in.payment.main.exception.ResourceNotFoundException;
import in.payment.main.repository.PaymentRepository;
import in.payment.main.util.RazorpayUtil;
import jakarta.servlet.http.HttpServletRequest;



@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RazorpayClient razorpayClient;
    
    @Value("${razorpay.key_secret}")
    private String razorpaySecret;
    
    @Autowired
    private RestTemplate restTemplate;

    @Value("${booking.service.url}")
    private String bookingServiceUrl;

    @Override
    public PaymentResponse createPayment(PaymentRequest request, Long userId, HttpServletRequest httpRequest) {
        try {
            // 1. Fetch booking details from Booking Service (forward JWT)
            String url = bookingServiceUrl + "/api/bookings/" + request.getBookingId();
            HttpHeaders headers = new HttpHeaders();
            String jwt = httpRequest.getHeader("Authorization");
            headers.set("Authorization", jwt);
            ResponseEntity<BookingResponse> bookingResponse = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(headers), BookingResponse.class
            );
            BookingResponse booking = bookingResponse.getBody();
            if (booking == null) throw new RuntimeException("Booking not found");

            // 2. Save payment locally using amount from Booking Service
            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setBookingId(request.getBookingId());
            payment.setAmount(booking.getAmount()); // Use amount from Booking Service
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment = paymentRepository.save(payment);

            // 3. Create Razorpay Order
            JSONObject options = new JSONObject();
            options.put("amount", (int) (payment.getAmount() * 100)); // Amount in paise
            options.put("currency", "INR");
            options.put("receipt", "receipt_" + payment.getId());

            Order order = razorpayClient.orders.create(options);

            // 4. Save Razorpay order ID
            payment.setRazorpayOrderId(order.get("id"));
            paymentRepository.save(payment);

            // 5. Return payment response
            PaymentResponse response = mapToResponse(payment);
            response.setRazorpayOrderId(order.get("id"));
            return response;

        } catch (Exception e) {
            logger.error("Failed to create Razorpay order", e);
            throw new RuntimeException("Payment creation failed");
        }
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return mapToResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse verifyPayment(Long paymentId, String razorpayPaymentId, String razorpaySignature, HttpServletRequest httpRequest) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        boolean isValid = RazorpayUtil.isSignatureValid(payment.getRazorpayOrderId(), razorpayPaymentId, razorpaySignature, razorpaySecret);

        if (!isValid) {
            throw new RuntimeException("Payment verification failed: invalid signature");
        }

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        
        notifyBookingService(payment.getBookingId(), httpRequest);

        return mapToResponse(payment);
    }
    
    // Now also forwards JWT to Booking Service
    private void notifyBookingService(Long bookingId, HttpServletRequest httpRequest) {
        String url = bookingServiceUrl + "/api/bookings/confirm-payment/" + bookingId;
        HttpHeaders headers = new HttpHeaders();
        String jwt = httpRequest.getHeader("Authorization");
        headers.set("Authorization", jwt);
        try {
            restTemplate.exchange(url, HttpMethod.PUT, new HttpEntity<>(headers), Void.class);
            logger.info("Booking confirmation sent for bookingId={}", bookingId);
        } catch (Exception ex) {
            logger.error("Failed to notify booking service for bookingId={}", bookingId, ex);
        }
    }

    // Helper Method
    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse res = new PaymentResponse();
        res.setId(payment.getId());
        res.setUserId(payment.getUserId());
        res.setBookingId(payment.getBookingId());
        res.setAmount(payment.getAmount());
        res.setStatus(payment.getPaymentStatus().toString());
        res.setPaymentDate(payment.getPaymentDate());
        res.setRazorpayOrderId(payment.getRazorpayOrderId());
        return res;
    }
}

