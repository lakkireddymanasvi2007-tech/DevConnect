package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public class CreateDeveloperRequestDTO {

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

    public CreateDeveloperRequestDTO() {
    }

    public CreateDeveloperRequestDTO(
            String name,
            String email,
            String phoneNumber,
            String bio,
            String city,
            Double yearsOfExperience,
            String gitHubUrl,
            String linkedInUrl,
            List<String> skills) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.yearsOfExperience = yearsOfExperience;
        this.gitHubUrl = gitHubUrl;
        this.linkedInUrl = linkedInUrl;
        this.skills = skills;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
