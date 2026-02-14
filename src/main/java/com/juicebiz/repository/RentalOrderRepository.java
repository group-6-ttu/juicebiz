package com.juicebiz.repository;

import com.juicebiz.entity.RentalOrder;
import com.juicebiz.entity.RentalOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RentalOrderRepository extends JpaRepository<RentalOrder, Long> {
    Optional<RentalOrder> findByOrderNumber(String orderNumber);
    List<RentalOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<RentalOrder> findAllByOrderByCreatedAtDesc();

    @Query("SELECT ro FROM RentalOrder ro WHERE ro.rentalProduct.id = :productId AND ro.status IN :statuses AND ((ro.startDate <= :endDate AND ro.endDate >= :startDate))")
    List<RentalOrder> findOverlappingOrders(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("statuses") List<RentalOrderStatus> statuses);
}
