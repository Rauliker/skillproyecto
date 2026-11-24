package com.skillswap.controller;

import com.skillswap.dto.request.UpdateUserSkillRequest;
import com.skillswap.dto.request.UserSkillRequest;
import com.skillswap.dto.response.SkillResponse;
import com.skillswap.dto.response.UserSkillResponse;
import com.skillswap.service.SkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SkillController {
    private final SkillService skillService;

    @GetMapping("/api/v1/skills")
    public List<SkillResponse> all() { return skillService.all(); }
    @GetMapping("/api/v1/skills/categories")
    public List<String> categories() { return skillService.categories(); }
    @GetMapping("/api/v1/skills/{id}")
    public SkillResponse get(@PathVariable Long id) { return skillService.get(id); }
    @GetMapping("/api/v1/users/me/skills")
    public List<UserSkillResponse> userSkills() { return skillService.authenticatedSkills(); }
    @PostMapping("/api/v1/users/me/skills")
    public ResponseEntity<UserSkillResponse> add(@Valid @RequestBody UserSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.add(request));
    }
    @PutMapping("/api/v1/users/me/skills/{id}")
    public UserSkillResponse update(@PathVariable Long id, @RequestBody UpdateUserSkillRequest request) {
        return skillService.update(id, request);
    }
    @DeleteMapping("/api/v1/users/me/skills/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        skillService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
