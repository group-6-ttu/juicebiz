package com.juicebiz.controller.admin;

import com.juicebiz.entity.RentalProduct;
import com.juicebiz.repository.RentalProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/rentals")
public class AdminRentalController {

    private final RentalProductRepository rentalProductRepository;

    public AdminRentalController(RentalProductRepository rentalProductRepository) {
        this.rentalProductRepository = rentalProductRepository;
    }

    @GetMapping
    public List<RentalProduct> all() {
        return rentalProductRepository.findAll();
    }

    @PostMapping
    public RentalProduct add(@RequestBody Map<String, Object> body) {
        RentalProduct p = new RentalProduct();
        p.setName((String) body.get("name"));
        p.setDescription((String) body.get("description"));
        p.setDailyRate(new java.math.BigDecimal(body.get("dailyRate").toString()));
        int total = ((Number) body.get("quantityTotal")).intValue();
        p.setQuantityTotal(total);
        p.setQuantityAvailable(body.containsKey("quantityAvailable") ? ((Number) body.get("quantityAvailable")).intValue() : total);
        p.setIsActive(body.get("isActive") != null ? (Boolean) body.get("isActive") : true);
        return rentalProductRepository.save(p);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        RentalProduct p = rentalProductRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        if (body.containsKey("name")) p.setName((String) body.get("name"));
        if (body.containsKey("description")) p.setDescription((String) body.get("description"));
        if (body.containsKey("dailyRate")) p.setDailyRate(new java.math.BigDecimal(body.get("dailyRate").toString()));
        if (body.containsKey("quantityTotal")) p.setQuantityTotal(((Number) body.get("quantityTotal")).intValue());
        if (body.containsKey("quantityAvailable")) p.setQuantityAvailable(((Number) body.get("quantityAvailable")).intValue());
        if (body.containsKey("isActive")) p.setIsActive((Boolean) body.get("isActive"));
        return ResponseEntity.ok(rentalProductRepository.save(p));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<?> updateAvailability(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        RentalProduct p = rentalProductRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        if (body.containsKey("quantityAvailable")) {
            int q = body.get("quantityAvailable");
            if (q < 0 || q > p.getQuantityTotal()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be between 0 and total"));
            }
            p.setQuantityAvailable(q);
            rentalProductRepository.save(p);
        }
        return ResponseEntity.ok(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        RentalProduct p = rentalProductRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.notFound().build();
        p.setIsActive(false);
        rentalProductRepository.save(p);
        return ResponseEntity.ok().build();
    }
}
