package com.travello.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.travello.entity.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByEmail(String email);
}