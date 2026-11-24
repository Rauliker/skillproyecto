package com.skillswap.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(
        columnNames = {"exchange_id", "reviewer_id"}))
@Getter @Setter @NoArgsConstructor
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "exchange_id")
    private Exchange exchange;
    @ManyToOne(optional = false) @JoinColumn(name = "reviewer_id")
    private User reviewer;
    @ManyToOne(optional = false) @JoinColumn(name = "reviewed_user_id")
    private User reviewedUser;
    @Column(nullable = false)
    private Integer rating;
    @Column(length = 2000)
    private String comment;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
