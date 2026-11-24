package com.skillswap.dto.response;

import java.util.List;

public record MatchResponse(
        Long id, String username, String firstName, String lastName, String profileImage,
        List<SkillResponse> offeredSkills, List<SkillResponse> wantedSkills,
        int compatibilityPercentage, String reason) {}
