package com.skillswap.repository;

import com.skillswap.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    @Query("select distinct u from User u join UserSkill us on us.user = u " +
            "join us.skill s where lower(s.name) like lower(concat('%', ?1, '%'))")
    java.util.List<User> searchBySkillName(String skill);
}
