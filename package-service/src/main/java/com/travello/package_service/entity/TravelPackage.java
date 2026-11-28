package com.travello.package_service.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "packages")
public class TravelPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long packageId;

    private String packageName;

    private String destination;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double price;

    private Integer availability;

    private Integer totalDays;

    @Column(columnDefinition = "TEXT")
    private String image;

    @OneToMany(
        mappedBy = "travelPackage",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public List<PackageDestination> getDestinations() {
        return destinations;
    }

    public void setDestinations(
            List<PackageDestination> destinations) {

        this.destinations.clear();

        if (destinations != null) {
            for (PackageDestination d : destinations) {
                addDestination(d);
            }
        }
    }

    public void addDestination(PackageDestination destination) {
        destination.setTravelPackage(this);
        this.destinations.add(destination);
    }
}