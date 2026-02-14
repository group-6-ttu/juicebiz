package com.juicebiz.repository;

import com.juicebiz.entity.ContainerType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContainerTypeRepository extends JpaRepository<ContainerType, Long> {
    List<ContainerType> findByIsActiveTrue();
}
