package com.skillswap.dto.response;

import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import com.skillswap.entity.UserSkill;

public record UserSkillResponse(Long id, SkillResponse skill, SkillType type, SkillLevel level, String description) {
    public static UserSkillResponse from(UserSkill us) {
        return new UserSkillResponse(us.getId(), SkillResponse.from(us.getSkill()),
                us.getType(), us.getLevel(), us.getDescription());
    }
}
