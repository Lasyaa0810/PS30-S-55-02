package com.travello.package_service.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.travello.package_service.entity.TravelPackage;
import com.travello.package_service.service.TravelPackageService;

@RestController
@RequestMapping("/api/packages")
public class TravelPackageController {

    private final TravelPackageService service;

    public TravelPackageController(TravelPackageService service) {
        this.service = service;
    }

    // Get all packages
    @GetMapping
    public List<TravelPackage> getAllPackages() {
        return service.getAllPackages();
    }

    // Get package by ID
    @GetMapping("/{id}")
    public ResponseEntity<TravelPackage> getPackageById(
            @PathVariable Long id) {

        Optional<TravelPackage> travelPackage =
                service.getPackageById(id);

        return travelPackage
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create package
    @PostMapping
    public TravelPackage createPackage(
            @RequestBody TravelPackage travelPackage) {

        return service.createPackage(travelPackage);
    }

    // Update package
    @PutMapping("/{id}")
    public ResponseEntity<TravelPackage> updatePackage(
            @PathVariable Long id,
            @RequestBody TravelPackage travelPackage) {

        TravelPackage updated =
                service.updatePackage(id, travelPackage);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // Decrease package availability
    @PutMapping("/{id}/decrease")
    public ResponseEntity<TravelPackage> decreaseAvailability(
            @PathVariable Long id) {

        try {

            TravelPackage updated =
                    service.decreaseAvailability(id);

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {

            return ResponseEntity.notFound().build();
        }
    }

    // Increase package availability (Compensating rollback / cancellation)
    @PutMapping("/{id}/increase")
    public ResponseEntity<TravelPackage> increaseAvailability(
            @PathVariable Long id) {

        try {
            TravelPackage updated =
                    service.increaseAvailability(id);

            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(
            @PathVariable Long id) {

        boolean deleted = service.deletePackage(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}