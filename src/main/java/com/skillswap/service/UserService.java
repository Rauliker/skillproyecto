package com.skillswap.service;

import com.skillswap.dto.request.UpdateUserRequest;
import com.skillswap.dto.response.ReviewResponse;
import com.skillswap.dto.response.UserResponse;
import com.skillswap.dto.response.UserSkillResponse;
import com.skillswap.entity.SkillType;
import com.skillswap.entity.User;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final ReviewRepository reviewRepository;
    private final ExchangeRepository exchangeRepository;
    private final AuthService authService;

    public List<UserResponse> list() {
        return userRepository.findAll().stream().map(this::profile).toList();
    }

    public UserResponse publicProfile(User user) {
        return profile(user);
    }

    private UserResponse profile(User user) {
        var skills = userSkillRepository.findByUser(user);
        var offers = skills.stream().filter(s -> s.getType() == SkillType.OFFER)
                .map(UserSkillResponse::from).toList();
        var wants = skills.stream().filter(s -> s.getType() == SkillType.WANT)
                .map(UserSkillResponse::from).toList();
        var reviews = reviewRepository.findByReviewedUser(user);
        double average = reviews.isEmpty() ? 0.0 :
                reviews.stream().mapToInt(r -> r.getRating()).average().orElse(0.0);
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getFirstName(),
                user.getLastName(), user.getBio(), user.getLocation(), user.getProfileImage(),
                user.getCreatedAt(), offers, wants, average);
    }

    public UserResponse get(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return publicProfile(user);
    }

    @Transactional
    public UserResponse update(UpdateUserRequest request) {
        User user = authService.getAuthenticatedUser();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setBio(request.bio());
        user.setLocation(request.location());
        user.setProfileImage(request.profileImage());
        userRepository.save(user);
        return publicProfile(user);
    }

    @Transactional
    public void deleteAuthenticatedUser() {
        User user = authService.getAuthenticatedUser();
        reviewRepository.deleteByReviewerOrReviewedUser(user, user);
        exchangeRepository.findParticipating(user).forEach(exchangeRepository::delete);
        userSkillRepository.deleteByUser(user);
        userRepository.delete(user);
    }

    public List<UserResponse> search(String skill) {
        return userRepository.searchBySkillName(skill).stream().map(this::publicProfile).toList();
    }

    public List<ReviewResponse> reviews(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return reviewRepository.findByReviewedUser(user).stream().map(ReviewResponse::from).toList();
    }
}
