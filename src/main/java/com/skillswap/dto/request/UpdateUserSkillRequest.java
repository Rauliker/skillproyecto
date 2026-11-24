package com.skillswap.dto.request;

import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;

public record UpdateUserSkillRequest(SkillType type, SkillLevel level, String description) {}
