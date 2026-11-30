package com.skillswap.service;

import com.skillswap.entity.User;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserSkillRepository userSkillRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ExchangeRepository exchangeRepository;
    @Mock
    private AuthService authService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, userSkillRepository, reviewRepository,
                exchangeRepository, authService);
    }

    @Test
    void listIncludesEmail() {
        User user = user();
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userSkillRepository.findByUser(user)).thenReturn(List.of());
        when(reviewRepository.findByReviewedUser(user)).thenReturn(List.of());

        assertEquals("ana@example.com", userService.list().get(0).email());
    }

    @Test
    void publicProfileIncludesEmail() {
        assertEquals("ana@example.com", userService.publicProfile(user()).email());
    }

    private User user() {
        User user = new User();
        user.setUsername("ana");
        user.setEmail("ana@example.com");
        return user;
    }
}
