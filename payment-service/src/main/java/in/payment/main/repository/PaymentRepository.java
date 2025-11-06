package in.payment.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.payment.main.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserId(Long userId);
}