package com.skillswap.service;

import com.skillswap.dto.response.MatchResponse;
import com.skillswap.dto.response.SkillResponse;
import com.skillswap.entity.SkillType;
import com.skillswap.entity.User;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final AuthService authService;

    public List<MatchResponse> matches(String skillFilter) {
        User current = authService.getAuthenticatedUser();
        var currentSkills = userSkillRepository.findByUser(current);
        var ownOffers = currentSkills.stream().filter(s -> s.getType() == SkillType.OFFER)
                .map(s -> s.getSkill().getId()).collect(java.util.stream.Collectors.toSet());
        var ownWants = currentSkills.stream().filter(s -> s.getType() == SkillType.WANT)
                .map(s -> s.getSkill().getId()).collect(java.util.stream.Collectors.toSet());
        List<MatchResponse> matches = new ArrayList<>();
        for (User candidate : userRepository.findAll()) {
            if (candidate.getId().equals(current.getId())) continue;
            var candidateSkills = userSkillRepository.findByUser(candidate);
            var candidateOffers = candidateSkills.stream().filter(s -> s.getType() == SkillType.OFFER)
                    .map(s -> s.getSkill()).toList();
            var candidateWants = candidateSkills.stream().filter(s -> s.getType() == SkillType.WANT)
                    .map(s -> s.getSkill()).toList();

            var mutualOffers = candidateWants.stream().filter(s -> ownOffers.contains(s.getId())).toList();
            var mutualWants = candidateOffers.stream().filter(s -> ownWants.contains(s.getId())).toList();
            if (!mutualOffers.isEmpty() && !mutualWants.isEmpty()) {
                if (skillFilter != null && !skillFilter.isBlank()) {
                    String filter = skillFilter.toLowerCase();
                    boolean matchesFilter = candidateOffers.stream().anyMatch(s ->
                            s.getName().toLowerCase().contains(filter))
                            || candidateWants.stream().anyMatch(s -> s.getName().toLowerCase().contains(filter));
                    if (!matchesFilter) continue;
                }
                int percentage = (int) ((mutualOffers.size() + mutualWants.size()) * 50.0 /
                        (Math.max(1, ownOffers.size() + ownWants.size())));
                percentage = Math.min(100, percentage);
                matches.add(new MatchResponse(candidate.getId(), candidate.getUsername(),
                        candidate.getFirstName(), candidate.getLastName(), candidate.getProfileImage(),
                        candidateOffers.stream().map(SkillResponse::from).toList(),
                        candidateWants.stream().map(SkillResponse::from).toList(),
                        percentage,
                        "Puede intercambiar " + mutualOffers.get(0).getName() + " por " + mutualWants.get(0).getName()));
            }
        }
        return matches;
    }
}
