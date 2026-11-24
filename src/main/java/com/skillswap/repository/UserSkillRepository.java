package com.skillswap.repository;

import com.skillswap.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUser(User user);
    Optional<UserSkill> findByUserAndSkillAndType(User user, Skill skill, SkillType type);
    boolean existsByUserAndSkillAndType(User user, Skill skill, SkillType type);
    void deleteByUser(User user);
}
