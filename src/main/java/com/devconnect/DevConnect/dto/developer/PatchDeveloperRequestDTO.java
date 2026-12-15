package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of a Developer resource.
 * Presence flags distinguish omitted JSON fields from explicit null values.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private Double yearsOfExperience;
    @JsonAlias({"githubUrl", "githubInURL"})
    private String gitHubUrl;

    @JsonAlias({"linkedinUrl", "linkedInURL"})
    private String linkedInUrl;
    private List<String> skills;

    private boolean namePresent;
    private boolean emailPresent;
    private boolean phoneNumberPresent;
    private boolean bioPresent;
    private boolean cityPresent;
    private boolean yearsOfExperiencePresent;
    private boolean gitHubUrlPresent;
    private boolean linkedInUrlPresent;
    private boolean skillsPresent;

    public PatchDeveloperRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberPresent = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityPresent = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperiencePresent = true;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlPresent = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlPresent = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    @JsonIgnore
    public boolean isNamePresent() {
        return namePresent;
    }

    @JsonIgnore
    public boolean isEmailPresent() {
        return emailPresent;
    }

    @JsonIgnore
    public boolean isPhoneNumberPresent() {
        return phoneNumberPresent;
    }

    @JsonIgnore
    public boolean isBioPresent() {
        return bioPresent;
    }

    @JsonIgnore
    public boolean isCityPresent() {
        return cityPresent;
    }

    @JsonIgnore
    public boolean isYearsOfExperiencePresent() {
        return yearsOfExperiencePresent;
    }

    @JsonIgnore
    public boolean isGitHubUrlPresent() {
        return gitHubUrlPresent;
    }

    @JsonIgnore
    public boolean isLinkedInUrlPresent() {
        return linkedInUrlPresent;
    }

    @JsonIgnore
    public boolean isSkillsPresent() {
        return skillsPresent;
    }
}
