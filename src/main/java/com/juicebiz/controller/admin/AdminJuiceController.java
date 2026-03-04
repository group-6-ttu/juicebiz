package com.juicebiz.controller.admin;

import com.juicebiz.entity.ContainerType;
import com.juicebiz.entity.JuiceFlavor;
import com.juicebiz.repository.ContainerTypeRepository;
import com.juicebiz.repository.JuiceFlavorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin API for catalog: CRUD juice flavors and container types.
 * Delete is soft (set isActive=false) so existing orders still reference the entity.
 */
@RestController
@RequestMapping("/api/admin/juices")
public class AdminJuiceController {

    private final JuiceFlavorRepository juiceFlavorRepository;
    private final ContainerTypeRepository containerTypeRepository;

    public AdminJuiceController(JuiceFlavorRepository juiceFlavorRepository, ContainerTypeRepository containerTypeRepository) {
        this.juiceFlavorRepository = juiceFlavorRepository;
        this.containerTypeRepository = containerTypeRepository;
    }

    @GetMapping("/flavors")
    public List<JuiceFlavor> allFlavors() {
        return juiceFlavorRepository.findAll();
    }

    @PostMapping("/flavors")
    public JuiceFlavor addFlavor(@RequestBody Map<String, Object> body) {
        JuiceFlavor f = new JuiceFlavor();
        f.setName((String) body.get("name"));
        f.setDescription((String) body.get("description"));
        f.setIsActive(body.get("isActive") != null ? (Boolean) body.get("isActive") : true);
        return juiceFlavorRepository.save(f);
    }

    @PutMapping("/flavors/{id}")
    public ResponseEntity<?> updateFlavor(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        JuiceFlavor f = juiceFlavorRepository.findById(id).orElse(null);
        if (f == null) return ResponseEntity.notFound().build();
        if (body.containsKey("name")) f.setName((String) body.get("name"));
        if (body.containsKey("description")) f.setDescription((String) body.get("description"));
        if (body.containsKey("isActive")) f.setIsActive((Boolean) body.get("isActive"));
        return ResponseEntity.ok(juiceFlavorRepository.save(f));
    }

    @DeleteMapping("/flavors/{id}")
    public ResponseEntity<?> deleteFlavor(@PathVariable Long id) {
        JuiceFlavor f = juiceFlavorRepository.findById(id).orElse(null);
        if (f == null) return ResponseEntity.notFound().build();
        f.setIsActive(false);
        juiceFlavorRepository.save(f);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/containers")
    public List<ContainerType> allContainers() {
        return containerTypeRepository.findAll();
    }

    @PostMapping("/containers")
    public ContainerType addContainer(@RequestBody Map<String, Object> body) {
        ContainerType c = new ContainerType();
        c.setName((String) body.get("name"));
        c.setCapacityMl(((Number) body.get("capacityMl")).intValue());
        c.setPrice(new java.math.BigDecimal(body.get("price").toString()));
        c.setIsActive(body.get("isActive") != null ? (Boolean) body.get("isActive") : true);
        return containerTypeRepository.save(c);
    }

    @PutMapping("/containers/{id}")
    public ResponseEntity<?> updateContainer(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ContainerType c = containerTypeRepository.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        if (body.containsKey("name")) c.setName((String) body.get("name"));
        if (body.containsKey("capacityMl")) c.setCapacityMl(((Number) body.get("capacityMl")).intValue());
        if (body.containsKey("price")) c.setPrice(new java.math.BigDecimal(body.get("price").toString()));
        if (body.containsKey("isActive")) c.setIsActive((Boolean) body.get("isActive"));
        return ResponseEntity.ok(containerTypeRepository.save(c));
    }

    @DeleteMapping("/containers/{id}")
    public ResponseEntity<?> deleteContainer(@PathVariable Long id) {
        ContainerType c = containerTypeRepository.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        c.setIsActive(false);
        containerTypeRepository.save(c);
        return ResponseEntity.ok().build();
    }
}
