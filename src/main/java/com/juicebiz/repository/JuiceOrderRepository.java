package com.juicebiz.repository;

import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Database access for JuiceOrder. findFiltered is used by admin order list with optional status, customer name, date range.
 */
public interface JuiceOrderRepository extends JpaRepository<JuiceOrder, Long> {
    Optional<JuiceOrder> findByOrderNumber(String orderNumber);
    List<JuiceOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<JuiceOrder> findAllByOrderByCreatedAtDesc();

    @Query("SELECT jo FROM JuiceOrder jo WHERE (:status IS NULL OR jo.status = :status) AND (:customerName IS NULL OR LOWER(jo.customer.fullName) LIKE LOWER(CONCAT('%', :customerName, '%'))) AND (:startDate IS NULL OR jo.createdAt >= :startDate) AND (:endDate IS NULL OR jo.createdAt <= :endDate)")
    List<JuiceOrder> findFiltered(@Param("status") JuiceOrderStatus status, @Param("customerName") String customerName, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
