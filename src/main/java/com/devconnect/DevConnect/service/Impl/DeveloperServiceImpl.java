package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolutionHelper skillResolutionHelper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolutionHelper skillResolutionHelper) {
        this.developerRepository = developerRepository;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }
        return developerRepository.findDevelopersBySkill(skill.trim())
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        String name = requireNonBlank(requestDTO.getName(), "name");
        String email = requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(requestDTO.getBio(), "bio");
        String city = normalizeOptional(requestDTO.getCity());
        String gitHubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());
        Double yearsOfExperience = validateYearsOfExperience(requestDTO.getYearsOfExperience());

        validateUniqueFields(email, phoneNumber, gitHubUrl, linkedInUrl, null);

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(city);
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setGithubInURL(gitHubUrl);
        developer.setLinkedInURL(linkedInUrl);
        developer.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));

        String name = requireNonBlank(requestDTO.getName(), "name");
        String email = requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(requestDTO.getBio(), "bio");
        String city = normalizeOptional(requestDTO.getCity());
        String gitHubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());
        Double yearsOfExperience = validateYearsOfExperience(requestDTO.getYearsOfExperience());

        validateUniqueFields(email, phoneNumber, gitHubUrl, linkedInUrl, developerId);

        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(city);
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setGithubInURL(gitHubUrl);
        developer.setLinkedInURL(linkedInUrl);
        developer.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));

        if (requestDTO.isNamePresent()) {
            developer.setName(requireNonBlank(requestDTO.getName(), "name"));
        }
        if (requestDTO.isEmailPresent()) {
            developer.setEmail(requireNonBlank(requestDTO.getEmail(), "email"));
        }
        if (requestDTO.isPhoneNumberPresent()) {
            developer.setPhoneNumber(requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber"));
        }
        if (requestDTO.isBioPresent()) {
            developer.setBio(requireNonBlank(requestDTO.getBio(), "bio"));
        }
        if (requestDTO.isCityPresent()) {
            developer.setCity(normalizeOptional(requestDTO.getCity()));
        }
        if (requestDTO.isYearsOfExperiencePresent()) {
            developer.setYearsOfExperience(validateYearsOfExperience(requestDTO.getYearsOfExperience()));
        }
        if (requestDTO.isGitHubUrlPresent()) {
            developer.setGithubInURL(normalizeOptional(requestDTO.getGitHubUrl()));
        }
        if (requestDTO.isLinkedInUrlPresent()) {
            developer.setLinkedInURL(normalizeOptional(requestDTO.getLinkedInUrl()));
        }
        if (requestDTO.isSkillsPresent()) {
            if (requestDTO.getSkills() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "skills cannot be null in PATCH; pass [] to clear skills");
            }
            developer.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));
        }

        validateUniqueFields(
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                developerId);

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required and must not be blank");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private Double validateYearsOfExperience(Double yearsOfExperience) {
        if (yearsOfExperience != null && (yearsOfExperience < 0 || yearsOfExperience > 60)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "yearsOfExperience must be between 0 and 60");
        }
        return yearsOfExperience;
    }

    private void validateUniqueFields(
            String email,
            String phoneNumber,
            String gitHubUrl,
            String linkedInUrl,
            Long currentDeveloperId) {

        developerRepository.findByEmail(email)
                .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Developer with this email already exists");
                });

        developerRepository.findByPhoneNumber(phoneNumber)
                .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Developer with this phoneNumber already exists");
                });

        if (gitHubUrl != null) {
            developerRepository.findByGithubInURL(gitHubUrl)
                    .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Developer with this gitHubUrl already exists");
                    });
        }

        if (linkedInUrl != null) {
            developerRepository.findByLinkedInURL(linkedInUrl)
                    .filter(existing -> !existing.getDeveloperId().equals(currentDeveloperId))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Developer with this linkedInUrl already exists");
                    });
        }
    }
}
