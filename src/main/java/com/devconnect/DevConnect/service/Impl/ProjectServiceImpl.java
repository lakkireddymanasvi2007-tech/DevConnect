package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolutionHelper skillResolutionHelper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolutionHelper skillResolutionHelper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolutionHelper = skillResolutionHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }
        return projectRepository.findProjectsBySkill(skill.trim())
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        String title = requireNonBlank(requestDTO.getTitle(), "title");
        String description = requireNonBlank(requestDTO.getDescription(), "description");
        ProjectStatus status = requireStatus(requestDTO.getStatus());
        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "ownerId");

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(status);
        project.setOwner(owner);
        project.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));
        syncMembers(project, requestDTO.getMembers());

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        String title = requireNonBlank(requestDTO.getTitle(), "title");
        String description = requireNonBlank(requestDTO.getDescription(), "description");
        ProjectStatus status = requireStatus(requestDTO.getStatus());
        Developer owner = resolveDeveloper(requestDTO.getOwnerId(), "ownerId");

        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(status);
        project.setOwner(owner);
        project.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));
        syncMembers(project, requestDTO.getMembers());

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        if (requestDTO.isTitlePresent()) {
            project.setTitle(requireNonBlank(requestDTO.getTitle(), "title"));
        }
        if (requestDTO.isDescriptionPresent()) {
            project.setDescription(requireNonBlank(requestDTO.getDescription(), "description"));
        }
        if (requestDTO.isStatusPresent()) {
            project.setStatus(requireStatus(requestDTO.getStatus()));
        }
        if (requestDTO.isOwnerIdPresent()) {
            project.setOwner(resolveDeveloper(requestDTO.getOwnerId(), "ownerId"));
        }
        if (requestDTO.isSkillsPresent()) {
            if (requestDTO.getSkills() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "skills cannot be null in PATCH; pass [] to clear skills");
            }
            project.setSkills(skillResolutionHelper.resolveSkills(requestDTO.getSkills()));
        }
        if (requestDTO.isMembersPresent()) {
            if (requestDTO.getMembers() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "members cannot be null in PATCH; pass [] to clear members");
            }
            syncMembers(project, requestDTO.getMembers());
        }

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required and must not be blank");
        }
        return value.trim();
    }

    private ProjectStatus requireStatus(ProjectStatus status) {
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required");
        }
        return status;
    }

    private Developer resolveDeveloper(Long developerId, String fieldName) {
        if (developerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));
    }

    /**
     * Reconciles ProjectMember rows in-place to preserve joinedAt for retained members
     * and avoid unique constraint conflicts when Hibernate flushes deletions and insertions.
     */
    private void syncMembers(Project project, List<ProjectMemberRequestDTO> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Set<Long> requestedDeveloperIds = new HashSet<>();

        for (ProjectMemberRequestDTO memberRequest : memberRequests) {
            if (memberRequest == null || memberRequest.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each member must specify developerId");
            }
            Long devId = memberRequest.getDeveloperId();
            if (!requestedDeveloperIds.add(devId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Duplicate developerId in project members: " + devId);
            }
        }

        // Remove members not in the new set
        project.getMembers().removeIf(existing ->
                !requestedDeveloperIds.contains(existing.getDeveloper().getDeveloperId()));

        // Map currently retained members by developerId
        Map<Long, ProjectMember> existingByDeveloperId = new HashMap<>();
        for (ProjectMember existing : project.getMembers()) {
            existingByDeveloperId.put(existing.getDeveloper().getDeveloperId(), existing);
        }

        // Update retained members or add new ones in request order
        for (ProjectMemberRequestDTO memberRequest : memberRequests) {
            Long devId = memberRequest.getDeveloperId();
            MemberRole role = memberRequest.getMemberRole() != null
                    ? memberRequest.getMemberRole()
                    : MemberRole.CONTRIBUTOR;

            ProjectMember existingMember = existingByDeveloperId.get(devId);
            if (existingMember != null) {
                existingMember.setMemberRole(role);
            } else {
                Developer memberDeveloper = resolveDeveloper(devId, "members.developerId");
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDeveloper);
                newMember.setMemberRole(role);
                project.getMembers().add(newMember);
            }
        }
    }
}
