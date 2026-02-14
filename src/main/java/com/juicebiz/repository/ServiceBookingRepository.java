package com.juicebiz.repository;

import com.juicebiz.entity.ServiceBooking;
import com.juicebiz.entity.ServiceBookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ServiceBookingRepository extends JpaRepository<ServiceBooking, Long> {
    Optional<ServiceBooking> findByBookingNumber(String bookingNumber);
    List<ServiceBooking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<ServiceBooking> findAllByOrderByCreatedAtDesc();
    List<ServiceBooking> findByServiceIdOrderByEventDateDesc(Long serviceId);
}
