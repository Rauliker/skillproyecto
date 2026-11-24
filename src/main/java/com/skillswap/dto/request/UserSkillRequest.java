package com.skillswap.dto.request;

import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import jakarta.validation.constraints.NotNull;

public record UserSkillRequest(
        @NotNull Long skillId,
        @NotNull SkillType type,
        @NotNull SkillLevel level,
        String description
) {}
