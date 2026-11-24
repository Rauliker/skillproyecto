package com.skillswap.controller;

import com.skillswap.dto.response.MatchResponse;
import com.skillswap.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService matchService;

    @GetMapping
    public List<MatchResponse> matches(@RequestParam(required = false) String skill) {
        return matchService.matches(skill);
    }
}
