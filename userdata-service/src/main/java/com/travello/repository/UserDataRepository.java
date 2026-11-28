package com.travello.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.travello.entity.UserData;

public interface UserDataRepository extends JpaRepository<UserData, Long> {

    List<UserData> findByEmail(String email);
}