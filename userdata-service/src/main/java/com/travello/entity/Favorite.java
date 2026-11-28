package com.travello.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "favorites")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String favoritePlace;

    @Column(columnDefinition = "TEXT")
    private String favoriteImage;

    @Column(columnDefinition = "TEXT")
    private String note;

    public Favorite() {
    }

    public Favorite(
            String email,
            String favoritePlace,
            String favoriteImage,
            String note) {

        this.email = email;
        this.favoritePlace = favoritePlace;
        this.favoriteImage = favoriteImage;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFavoritePlace() {
        return favoritePlace;
    }

    public void setFavoritePlace(String favoritePlace) {
        this.favoritePlace = favoritePlace;
    }

    public String getFavoriteImage() {
        return favoriteImage;
    }

    public void setFavoriteImage(String favoriteImage) {
        this.favoriteImage = favoriteImage;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}