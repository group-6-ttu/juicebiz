package com.juicebiz.repository;

import com.juicebiz.entity.JuiceFlavor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JuiceFlavorRepository extends JpaRepository<JuiceFlavor, Long> {
    List<JuiceFlavor> findByIsActiveTrue();
}
