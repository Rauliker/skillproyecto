package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_skills", uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "skill_id", "type"}))
@Getter @Setter @NoArgsConstructor
public class UserSkill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    private User user;
    @ManyToOne(optional = false) @JoinColumn(name = "skill_id")
    private Skill skill;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SkillType type;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private SkillLevel level;
    @Column(length = 1000)
    private String description;
}
