package com.juicebiz.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "service_calendar", uniqueConstraints = @UniqueConstraint(columnNames = {"service_id", "available_date"}))
public class ServiceCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    @Column(name = "available_date", nullable = false)
    private LocalDate availableDate;

    @Column(name = "is_booked", nullable = false)
    private Boolean isBooked = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    public LocalDate getAvailableDate() { return availableDate; }
    public void setAvailableDate(LocalDate availableDate) { this.availableDate = availableDate; }
    public Boolean getIsBooked() { return isBooked; }
    public void setIsBooked(Boolean isBooked) { this.isBooked = isBooked; }
}
