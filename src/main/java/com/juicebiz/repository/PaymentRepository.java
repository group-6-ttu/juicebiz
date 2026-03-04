package com.juicebiz.repository;

import com.juicebiz.entity.OrderType;
import com.juicebiz.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Database access for Payment. sumAmountBetween is used for revenue reports (admin dashboard and reports).
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByCustomerIdOrderByPaymentDateDesc(Long customerId);
    List<Payment> findByOrderTypeAndOrderId(OrderType orderType, Long orderId);
    List<Payment> findAllByOrderByPaymentDateDesc();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :start AND p.paymentDate <= :end")
    java.math.BigDecimal sumAmountBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
