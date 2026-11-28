package com.travello.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.travello.dto.TravelPackage;

@FeignClient(name = "PACKAGE-SERVICE")
public interface PackageClient {

    @GetMapping("/api/packages/{id}")
    TravelPackage getPackageById(
            @PathVariable("id") Long id);

    @PutMapping("/api/packages/{id}/decrease")
    TravelPackage decreaseAvailability(
            @PathVariable("id") Long id);

    @PutMapping("/api/packages/{id}/increase")
    TravelPackage increaseAvailability(
            @PathVariable("id") Long id);
}