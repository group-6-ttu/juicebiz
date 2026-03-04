package com.juicebiz.repository;

import com.juicebiz.entity.ContainerType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Database access for ContainerType. findByIsActiveTrue used by shop; admin uses findAll(). */
public interface ContainerTypeRepository extends JpaRepository<ContainerType, Long> {
    List<ContainerType> findByIsActiveTrue();
}
