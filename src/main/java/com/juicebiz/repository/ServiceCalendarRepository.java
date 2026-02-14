package com.juicebiz.repository;

import com.juicebiz.entity.ServiceCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ServiceCalendarRepository extends JpaRepository<ServiceCalendar, Long> {
    List<ServiceCalendar> findByServiceIdAndAvailableDateAfterAndIsBookedFalse(Long serviceId, LocalDate date);
    List<ServiceCalendar> findByServiceIdAndAvailableDateBetweenOrderByAvailableDate(Long serviceId, LocalDate start, LocalDate end);
    Optional<ServiceCalendar> findByServiceIdAndAvailableDate(Long serviceId, LocalDate date);
    List<ServiceCalendar> findByServiceIdOrderByAvailableDate(Long serviceId);
}
