package com.skillswap.dto.response;

import com.skillswap.entity.User;
import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id, String username, String email, String firstName, String lastName,
        String bio, String location, String profileImage, LocalDateTime createdAt,
        List<UserSkillResponse> offers, List<UserSkillResponse> wants, Double averageRating) {
    public static UserResponse basic(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFirstName(),
                user.getLastName(), user.getBio(), user.getLocation(), user.getProfileImage(),
                user.getCreatedAt(), List.of(), List.of(), null);
    }
}
