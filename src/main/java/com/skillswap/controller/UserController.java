package com.skillswap.controller;

import com.skillswap.dto.request.UpdateUserRequest;
import com.skillswap.dto.response.ReviewResponse;
import com.skillswap.dto.response.UserResponse;
import com.skillswap.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public List<UserResponse> list() { return userService.list(); }
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) { return userService.get(id); }
    @PutMapping("/me")
    public UserResponse update(@Valid @RequestBody UpdateUserRequest request) {
        return userService.update(request);
    }
    @DeleteMapping("/me")
    public ResponseEntity<Void> delete() {
        userService.deleteAuthenticatedUser();
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/search")
    public List<UserResponse> search(@RequestParam String skill) { return userService.search(skill); }
    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> reviews(@PathVariable Long id) { return userService.reviews(id); }
}
