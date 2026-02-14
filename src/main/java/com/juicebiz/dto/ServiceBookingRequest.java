package com.juicebiz.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ServiceBookingRequest {
    @NotNull(message = "Service is required")
    private Long serviceId;

    @NotNull(message = "Event date is required")
    @FutureOrPresent(message = "Event date must be today or future")
    private LocalDate eventDate;

    private Long serviceCalendarId; // optional, if selecting from calendar

    private String locationAddress;
    private String specialRequests;

    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public Long getServiceCalendarId() { return serviceCalendarId; }
    public void setServiceCalendarId(Long serviceCalendarId) { this.serviceCalendarId = serviceCalendarId; }
    public String getLocationAddress() { return locationAddress; }
    public void setLocationAddress(String locationAddress) { this.locationAddress = locationAddress; }
    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
}
