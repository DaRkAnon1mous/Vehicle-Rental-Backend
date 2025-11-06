package in.payment.main.service;

import java.util.List;

import in.payment.main.dto.PaymentRequest;
import in.payment.main.dto.PaymentResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest request, Long userId, HttpServletRequest httpRequest);
    PaymentResponse getPaymentById(Long id);
    List<PaymentResponse> getPaymentsByUserId(Long userId);
    PaymentResponse verifyPayment(Long paymentId, String razorpayPaymentId, String razorpaySignature, HttpServletRequest httpRequest);
}