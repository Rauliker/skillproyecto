package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "exchanges")
@Getter @Setter @NoArgsConstructor
public class Exchange {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "requester_id")
    private User requester;
    @ManyToOne(optional = false) @JoinColumn(name = "receiver_id")
    private User receiver;
    @ManyToOne(optional = false) @JoinColumn(name = "offered_skill_id")
    private Skill offeredSkill;
    @ManyToOne(optional = false) @JoinColumn(name = "requested_skill_id")
    private Skill requestedSkill;
    @Column(length = 2000)
    private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private ExchangeStatus status = ExchangeStatus.PENDING;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
}
