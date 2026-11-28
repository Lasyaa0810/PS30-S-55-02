package com.travello.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.travello.entity.Favorite;
import com.travello.repository.FavoriteRepository;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;

    public FavoriteController(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    // =====================================================
    // GET ALL FAVORITES FOR A USER
    // =====================================================

    @GetMapping("/{email}")
    public ResponseEntity<List<Favorite>> getFavorites(
            @PathVariable String email) {

        List<Favorite> favorites =
                favoriteRepository.findByEmail(email);

        return ResponseEntity.ok(favorites);
    }

    // =====================================================
    // ADD NEW FAVORITE
    // =====================================================

    @PostMapping("/save")
    public ResponseEntity<Favorite> saveFavorite(
            @RequestBody Favorite favorite) {

        Favorite savedFavorite =
                favoriteRepository.save(favorite);

        return ResponseEntity.ok(savedFavorite);
    }

    // =====================================================
    // DELETE FAVORITE
    // =====================================================

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteFavorite(
            @PathVariable Long id) {

        Optional<Favorite> favorite =
                favoriteRepository.findById(id);

        if (favorite.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        favoriteRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}