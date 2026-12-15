package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;

import java.time.LocalDateTime;

/**
 * Bounded summary DTO representing a ProjectMember without exposing nested JPA entity graphs.
 */
public class ProjectMemberSummaryDTO {

    private Long developerId;
    private String developerName;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public static ProjectMemberSummaryDTO from(ProjectMember projectMember) {
        ProjectMemberSummaryDTO dto = new ProjectMemberSummaryDTO();
        if (projectMember.getDeveloper() != null) {
            dto.developerId = projectMember.getDeveloper().getDeveloperId();
            dto.developerName = projectMember.getDeveloper().getName();
        }
        dto.memberRole = projectMember.getMemberRole();
        dto.joinedAt = projectMember.getJoinedAt();
        return dto;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
