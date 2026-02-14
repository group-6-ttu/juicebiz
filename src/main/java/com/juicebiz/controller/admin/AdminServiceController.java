package com.juicebiz.controller.admin;

import com.juicebiz.entity.Service;
import com.juicebiz.entity.ServiceCalendar;
import com.juicebiz.repository.ServiceCalendarRepository;
import com.juicebiz.repository.ServiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/services")
public class AdminServiceController {

    private final ServiceRepository serviceRepository;
    private final ServiceCalendarRepository serviceCalendarRepository;

    public AdminServiceController(ServiceRepository serviceRepository, ServiceCalendarRepository serviceCalendarRepository) {
        this.serviceRepository = serviceRepository;
        this.serviceCalendarRepository = serviceCalendarRepository;
    }

    @GetMapping
    public List<Service> all() {
        return serviceRepository.findAll();
    }

    @PostMapping
    public Service add(@RequestBody Map<String, Object> body) {
        Service s = new Service();
        s.setName((String) body.get("name"));
        s.setDescription((String) body.get("description"));
        s.setBasePrice(new java.math.BigDecimal(body.get("basePrice").toString()));
        s.setIsActive(body.get("isActive") != null ? (Boolean) body.get("isActive") : true);
        return serviceRepository.save(s);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Service s = serviceRepository.findById(id).orElse(null);
        if (s == null) return ResponseEntity.notFound().build();
        if (body.containsKey("name")) s.setName((String) body.get("name"));
        if (body.containsKey("description")) s.setDescription((String) body.get("description"));
        if (body.containsKey("basePrice")) s.setBasePrice(new java.math.BigDecimal(body.get("basePrice").toString()));
        if (body.containsKey("isActive")) s.setIsActive((Boolean) body.get("isActive"));
        return ResponseEntity.ok(serviceRepository.save(s));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Service s = serviceRepository.findById(id).orElse(null);
        if (s == null) return ResponseEntity.notFound().build();
        s.setIsActive(false);
        serviceRepository.save(s);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/calendar")
    public List<ServiceCalendar> getCalendar(@PathVariable Long id) {
        return serviceCalendarRepository.findByServiceIdOrderByAvailableDate(id);
    }

    @PostMapping("/{id}/calendar")
    public ResponseEntity<?> addCalendarDate(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Service service = serviceRepository.findById(id).orElse(null);
        if (service == null) return ResponseEntity.notFound().build();
        LocalDate date = LocalDate.parse(body.get("availableDate"));
        if (serviceCalendarRepository.findByServiceIdAndAvailableDate(id, date).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Date already exists"));
        }
        ServiceCalendar cal = new ServiceCalendar();
        cal.setService(service);
        cal.setAvailableDate(date);
        cal.setIsBooked(false);
        return ResponseEntity.ok(serviceCalendarRepository.save(cal));
    }

    @DeleteMapping("/calendar/{calendarId}")
    public ResponseEntity<?> removeCalendarDate(@PathVariable Long calendarId) {
        ServiceCalendar cal = serviceCalendarRepository.findById(calendarId).orElse(null);
        if (cal == null) return ResponseEntity.notFound().build();
        if (cal.getIsBooked()) return ResponseEntity.badRequest().body(Map.of("error", "Date is booked"));
        serviceCalendarRepository.delete(cal);
        return ResponseEntity.ok().build();
    }
}
