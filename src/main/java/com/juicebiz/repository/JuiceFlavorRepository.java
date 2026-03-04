package com.juicebiz.repository;

import com.juicebiz.entity.JuiceFlavor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Database access for JuiceFlavor. findByIsActiveTrue used by shop; admin uses findAll(). */
public interface JuiceFlavorRepository extends JpaRepository<JuiceFlavor, Long> {
    List<JuiceFlavor> findByIsActiveTrue();
}
