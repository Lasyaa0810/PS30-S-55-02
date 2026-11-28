package com.travello.package_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.travello.package_service.entity.TravelPackage;

public interface TravelPackageRepository
        extends JpaRepository<TravelPackage, Long> {

}