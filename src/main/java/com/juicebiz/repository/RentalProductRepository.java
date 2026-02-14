package com.juicebiz.repository;

import com.juicebiz.entity.RentalProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentalProductRepository extends JpaRepository<RentalProduct, Long> {
    List<RentalProduct> findByIsActiveTrue();
}
