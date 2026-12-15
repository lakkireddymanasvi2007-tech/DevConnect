package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared service helper for resolving skill names into persisted Skill entities.
 */
@Component
public class SkillResolutionHelper {

    private static final String DEFAULT_CATEGORY = "GENERAL";

    private final SkillRepository skillRepository;

    public SkillResolutionHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        List<Skill> resolved = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill name must not be blank");
            }
            String trimmed = rawName.trim();
            String normalized = trimmed.toLowerCase();
            if (!seen.add(normalized)) {
                continue;
            }

            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, DEFAULT_CATEGORY)));
            resolved.add(skill);
        }

        return resolved;
    }
}
