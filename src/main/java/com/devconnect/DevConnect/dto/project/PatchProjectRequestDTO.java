package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of a Project resource.
 * Presence flags distinguish omitted JSON fields from explicit null values.
 */
public class PatchProjectRequestDTO {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<String> skills;
    private List<ProjectMemberRequestDTO> members;

    private boolean titlePresent;
    private boolean descriptionPresent;
    private boolean statusPresent;
    private boolean ownerIdPresent;
    private boolean skillsPresent;
    private boolean membersPresent;

    public PatchProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusPresent = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersPresent = true;
    }

    @JsonIgnore
    public boolean isTitlePresent() {
        return titlePresent;
    }

    @JsonIgnore
    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonIgnore
    public boolean isStatusPresent() {
        return statusPresent;
    }

    @JsonIgnore
    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    @JsonIgnore
    public boolean isSkillsPresent() {
        return skillsPresent;
    }

    @JsonIgnore
    public boolean isMembersPresent() {
        return membersPresent;
    }
}
