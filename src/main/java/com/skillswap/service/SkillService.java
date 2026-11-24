package com.skillswap.service;

import com.skillswap.dto.request.UpdateUserSkillRequest;
import com.skillswap.dto.request.UserSkillRequest;
import com.skillswap.dto.response.SkillResponse;
import com.skillswap.dto.response.UserSkillResponse;
import com.skillswap.entity.Skill;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.exception.BusinessException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final AuthService authService;

    public List<SkillResponse> all() {
        return skillRepository.findAll().stream().map(SkillResponse::from).toList();
    }
    public SkillResponse get(Long id) {
        return SkillResponse.from(skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada")));
    }
    public List<String> categories() {
        return skillRepository.findAll().stream().map(Skill::getCategory)
                .filter(c -> c != null).distinct().sorted().toList();
    }
    public List<UserSkillResponse> authenticatedSkills() {
        User user = authService.getAuthenticatedUser();
        return userSkillRepository.findByUser(user).stream().map(UserSkillResponse::from).toList();
    }
    @Transactional
    public UserSkillResponse add(UserSkillRequest request) {
        User user = authService.getAuthenticatedUser();
        Skill skill = skillRepository.findById(request.skillId())
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada"));
        if (userSkillRepository.existsByUserAndSkillAndType(user, skill, request.type()))
            throw new BusinessException("La habilidad ya existe en tu perfil con ese tipo");
        UserSkill us = new UserSkill();
        us.setUser(user); us.setSkill(skill); us.setType(request.type());
        us.setLevel(request.level()); us.setDescription(request.description());
        return UserSkillResponse.from(userSkillRepository.save(us));
    }
    @Transactional
    public UserSkillResponse update(Long id, UpdateUserSkillRequest request) {
        User user = authService.getAuthenticatedUser();
        UserSkill us = userSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad de usuario no encontrada"));
        if (!us.getUser().getId().equals(user.getId()))
            throw new BusinessException("No puedes modificar una habilidad que no te pertenece");
        if (request.type() != null) us.setType(request.type());
        if (request.level() != null) us.setLevel(request.level());
        if (request.description() != null) us.setDescription(request.description());
        return UserSkillResponse.from(userSkillRepository.save(us));
    }
    @Transactional
    public void delete(Long id) {
        User user = authService.getAuthenticatedUser();
        UserSkill us = userSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad de usuario no encontrada"));
        if (!us.getUser().getId().equals(user.getId()))
            throw new BusinessException("No puedes eliminar una habilidad que no te pertenece");
        userSkillRepository.delete(us);
    }

    @Bean
    public CommandLineRunner seedSkills() {
        return args -> {
            if (skillRepository.count() == 0) {
                seed("Java", "Programación backend con Java", "Tecnología");
                seed("Angular", "Desarrollo frontend con Angular", "Tecnología");
                seed("Python", "Programación y automatización", "Tecnología");
                seed("Inglés", "Comunicación en inglés", "Idiomas");
                seed("Francés", "Comunicación en francés", "Idiomas");
                seed("Diseño gráfico", "Diseño visual y identidad", "Arte");
                seed("Fotografía", "Fotografía y edición", "Arte");
                seed("Cocina", "Cocina y gastronomía", "Vida");
            }
        };
    }
    private void seed(String name, String description, String category) {
        Skill skill = new Skill();
        skill.setName(name); skill.setDescription(description); skill.setCategory(category);
        skillRepository.save(skill);
    }
}
