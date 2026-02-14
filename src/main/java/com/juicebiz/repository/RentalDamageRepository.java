package com.juicebiz.repository;

import com.juicebiz.entity.RentalDamage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentalDamageRepository extends JpaRepository<RentalDamage, Long> {
    List<RentalDamage> findByRentalOrderIdOrderByRecordedAtDesc(Long rentalOrderId);
}
