package com.juicebiz.service;

import com.juicebiz.dto.ServiceBookingRequest;
import com.juicebiz.entity.Service;
import com.juicebiz.entity.ServiceBooking;
import com.juicebiz.entity.ServiceBookingStatus;
import com.juicebiz.entity.ServiceCalendar;
import com.juicebiz.repository.ServiceBookingRepository;
import com.juicebiz.repository.ServiceCalendarRepository;
import com.juicebiz.repository.ServiceRepository;
import com.juicebiz.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
public class ServiceBookingService {

    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final ServiceBookingRepository serviceBookingRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceCalendarRepository serviceCalendarRepository;
    private final UserRepository userRepository;

    public ServiceBookingService(ServiceBookingRepository serviceBookingRepository, ServiceRepository serviceRepository,
                                 ServiceCalendarRepository serviceCalendarRepository, UserRepository userRepository) {
        this.serviceBookingRepository = serviceBookingRepository;
        this.serviceRepository = serviceRepository;
        this.serviceCalendarRepository = serviceCalendarRepository;
        this.userRepository = userRepository;
    }

    public List<ServiceCalendar> getAvailableDates(Long serviceId, java.time.LocalDate from) {
        return serviceCalendarRepository.findByServiceIdAndAvailableDateAfterAndIsBookedFalse(serviceId, from == null ? java.time.LocalDate.now().minusDays(1) : from);
    }

    @Transactional
    public ServiceBooking create(Long customerId, ServiceBookingRequest req) {
        var customer = userRepository.findById(customerId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Service service = serviceRepository.findById(req.getServiceId()).orElseThrow(() -> new IllegalArgumentException("Service not found"));
        if (!service.getIsActive()) throw new IllegalArgumentException("Service is not available");

        ServiceCalendar calendarEntry = null;
        if (req.getServiceCalendarId() != null) {
            calendarEntry = serviceCalendarRepository.findById(req.getServiceCalendarId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid calendar date"));
            if (!calendarEntry.getService().getId().equals(service.getId()) || calendarEntry.getIsBooked()) {
                throw new IllegalArgumentException("Selected date is not available");
            }
        } else {
            Optional<ServiceCalendar> opt = serviceCalendarRepository.findByServiceIdAndAvailableDate(service.getId(), req.getEventDate());
            if (opt.isEmpty()) throw new IllegalArgumentException("Date is not available for booking");
            calendarEntry = opt.get();
            if (calendarEntry.getIsBooked()) throw new IllegalArgumentException("Date is already booked");
        }

        ServiceBooking booking = new ServiceBooking();
        booking.setBookingNumber("SB" + System.currentTimeMillis());
        booking.setCustomer(customer);
        booking.setService(service);
        booking.setServiceCalendar(calendarEntry);
        booking.setEventDate(req.getEventDate());
        booking.setTotalAmount(service.getBasePrice());
        booking.setAmountPaid(BigDecimal.ZERO);
        booking.setStatus(ServiceBookingStatus.PENDING);
        booking.setLocationAddress(req.getLocationAddress());
        booking.setSpecialRequests(req.getSpecialRequests());

        calendarEntry.setIsBooked(true);
        serviceCalendarRepository.save(calendarEntry);
        return serviceBookingRepository.save(booking);
    }

    public List<ServiceBooking> findByCustomerId(Long customerId) {
        return serviceBookingRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public ServiceBooking getById(Long id) {
        return serviceBookingRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    }

    public boolean canCancel(ServiceBooking booking) {
        return booking.getStatus() == ServiceBookingStatus.PENDING || booking.getStatus() == ServiceBookingStatus.CONFIRMED;
    }

    @Transactional
    public ServiceBooking cancel(Long bookingId, Long customerId) {
        ServiceBooking booking = getById(bookingId);
        if (!booking.getCustomer().getId().equals(customerId)) throw new IllegalArgumentException("Not authorized");
        if (!canCancel(booking)) throw new IllegalArgumentException("Booking cannot be cancelled");
        booking.setStatus(ServiceBookingStatus.CANCELLED);
        if (booking.getServiceCalendar() != null) {
            booking.getServiceCalendar().setIsBooked(false);
            serviceCalendarRepository.save(booking.getServiceCalendar());
        }
        return serviceBookingRepository.save(booking);
    }

    public BigDecimal getMinimumPayment(ServiceBooking booking) {
        return booking.getTotalAmount().multiply(MIN_PAYMENT_PERCENT).setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
