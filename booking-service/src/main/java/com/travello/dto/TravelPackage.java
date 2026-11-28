package com.travello.dto;

import java.util.ArrayList;
import java.util.List;

public class TravelPackage {

    private Long packageId;
    private String packageName;
    private String destination;
    private Double price;
    private Integer availability;
    private Integer totalDays;

    private List<PackageDestination> destinations =
            new ArrayList<>();

    public TravelPackage() {
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getAvailability() {
        return availability;
    }

    public void setAvailability(Integer availability) {
        this.availability = availability;
    }

    public Integer getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(Integer totalDays) {
        this.totalDays = totalDays;
    }

    public List<PackageDestination> getDestinations() {
        return destinations;
    }

    public void setDestinations(
            List<PackageDestination> destinations) {
        this.destinations = destinations;
    }
}