package com.spongebob.magic_conch_backend.controller;

import com.spongebob.magic_conch_backend.model.User;
import com.spongebob.magic_conch_backend.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class UserAdminController {
    private final UserRepository userRepository;

    public UserAdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ROOT')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ROOT')")
    public void deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
    }
}