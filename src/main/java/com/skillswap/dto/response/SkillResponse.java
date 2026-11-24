package com.skillswap.dto.response;

import com.skillswap.entity.Skill;

public record SkillResponse(Long id, String name, String description, String category) {
    public static SkillResponse from(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName(), skill.getDescription(), skill.getCategory());
    }
}
