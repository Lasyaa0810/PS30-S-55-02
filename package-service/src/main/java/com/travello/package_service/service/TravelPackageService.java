package com.travello.package_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.travello.package_service.entity.TravelPackage;
import com.travello.package_service.repository.TravelPackageRepository;

@Service
public class TravelPackageService {

    private final TravelPackageRepository repository;

    public TravelPackageService(TravelPackageRepository repository) {
        this.repository = repository;
    }

    public List<TravelPackage> getAllPackages() {
        return repository.findAll();
    }

    public Optional<TravelPackage> getPackageById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public TravelPackage createPackage(TravelPackage travelPackage) {
        return repository.save(travelPackage);
    }

    @Transactional
    public TravelPackage updatePackage(
            Long id,
            TravelPackage travelPackage) {

        Optional<TravelPackage> optional =
                repository.findById(id);

        if (optional.isEmpty()) {
            return null;
        }

        TravelPackage existing = optional.get();

        existing.setPackageName(travelPackage.getPackageName());
        existing.setDestination(travelPackage.getDestination());
        existing.setDescription(travelPackage.getDescription());
        existing.setPrice(travelPackage.getPrice());
        existing.setAvailability(travelPackage.getAvailability());
        existing.setTotalDays(travelPackage.getTotalDays());
        existing.setImage(travelPackage.getImage());

        existing.setDestinations(travelPackage.getDestinations());

        return repository.save(existing);
    }

    public boolean deletePackage(Long id) {

        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }

    @Transactional
    public TravelPackage decreaseAvailability(Long id) {

        TravelPackage travelPackage =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Package not found"));

        if (travelPackage.getAvailability() == null ||
                travelPackage.getAvailability() <= 0) {

            throw new RuntimeException("Package is not available");
        }

        travelPackage.setAvailability(
                travelPackage.getAvailability() - 1);

        return repository.save(travelPackage);
    }

    @Transactional
    public TravelPackage increaseAvailability(Long id) {

        TravelPackage travelPackage =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Package not found"));

        int current = travelPackage.getAvailability() == null ? 0 : travelPackage.getAvailability();
        travelPackage.setAvailability(current + 1);

        return repository.save(travelPackage);
    }
}