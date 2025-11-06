package in.payment.main.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.payment.main.dto.PaymentRequest;
import in.payment.main.dto.PaymentResponse;
import in.payment.main.service.PaymentService;
import in.payment.main.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    // 1. Create a Payment Order
    @PostMapping("/create")
    public ResponseEntity<PaymentResponse> createPayment(@RequestBody PaymentRequest request, HttpServletRequest httpRequest) {
        // Get userId from Security Context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        logger.info("Creating payment for userId={}", userId);

        // Pass HttpServletRequest only if you need to forward JWT
        PaymentResponse response = paymentService.createPayment(request, userId, httpRequest);
        return ResponseEntity.ok(response);
    }

    // 2. Get Payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/verifypayment/{id}")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @PathVariable Long id,
            @RequestParam("payment_id") String razorpayPaymentId,
            @RequestParam("signature") String razorpaySignature,
            HttpServletRequest httpRequest) {

        // Pass HttpServletRequest only if you need to forward JWT
        PaymentResponse verified = paymentService.verifyPayment(id, razorpayPaymentId, razorpaySignature, httpRequest);
        return ResponseEntity.ok(verified);
    }
}