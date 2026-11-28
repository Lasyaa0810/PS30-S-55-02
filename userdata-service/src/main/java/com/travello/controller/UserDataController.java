package com.travello.controller;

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

import com.travello.entity.UserData;
import com.travello.repository.UserDataRepository;

@RestController
@RequestMapping("/api/userdata")
public class UserDataController {

    private final UserDataRepository userDataRepository;

    public UserDataController(UserDataRepository userDataRepository) {
        this.userDataRepository = userDataRepository;
    }

    // =====================================================
    // GET ALL JOURNEY RECORDS FOR A USER
    // =====================================================

    @GetMapping("/{email}")
    public ResponseEntity<List<UserData>> getUserData(
            @PathVariable String email) {

        List<UserData> data =
                userDataRepository.findByEmail(email);

        return ResponseEntity.ok(data);
    }

    // =====================================================
    // ADD NEW JOURNEY RECORD
    // =====================================================

    @PostMapping("/save")
    public ResponseEntity<UserData> saveUserData(
            @RequestBody UserData userData) {

        UserData savedData =
                userDataRepository.save(userData);

        return ResponseEntity.ok(savedData);
    }

    // =====================================================
    // UPDATE JOURNEY RECORD
    // =====================================================

    @PutMapping("/update/{id}")
    public ResponseEntity<UserData> updateUserData(
            @PathVariable Long id,
            @RequestBody UserData updatedData) {

        Optional<UserData> existingData =
                userDataRepository.findById(id);

        if (existingData.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        UserData userData = existingData.get();

        userData.setEmail(updatedData.getEmail());
        userData.setPlace(updatedData.getPlace());
        userData.setRating(updatedData.getRating());
        userData.setNote(updatedData.getNote());

        UserData savedData =
                userDataRepository.save(userData);

        return ResponseEntity.ok(savedData);
    }

    // =====================================================
    // DELETE JOURNEY RECORD
    // =====================================================

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUserData(
            @PathVariable Long id) {

        if (!userDataRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        userDataRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}