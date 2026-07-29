package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.IssueSeverity;
import com.mycotech.backend.domain.enumeration.IssueStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.BatchIssue} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BatchIssueDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant detectedAt;

    @NotNull
    @Size(max = 160)
    private String title;

    @Size(max = 80)
    private String issueType;

    @NotNull
    private IssueSeverity severity;

    @NotNull
    private IssueStatus status;

    @Lob
    private String notes;

    @Size(max = 500)
    private String imageUrl;

    private Instant resolvedAt;

    @NotNull
    private FarmDTO farm;

    private CultivationBatchDTO batch;

    private GrowingRoomDTO room;

    private UserDTO reportedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public void setDetectedAt(Instant detectedAt) {
        this.detectedAt = detectedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public IssueSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(IssueSeverity severity) {
        this.severity = severity;
    }

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public CultivationBatchDTO getBatch() {
        return batch;
    }

    public void setBatch(CultivationBatchDTO batch) {
        this.batch = batch;
    }

    public GrowingRoomDTO getRoom() {
        return room;
    }

    public void setRoom(GrowingRoomDTO room) {
        this.room = room;
    }

    public UserDTO getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(UserDTO reportedBy) {
        this.reportedBy = reportedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BatchIssueDTO)) {
            return false;
        }

        BatchIssueDTO batchIssueDTO = (BatchIssueDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, batchIssueDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BatchIssueDTO{" +
            "id=" + getId() +
            ", detectedAt='" + getDetectedAt() + "'" +
            ", title='" + getTitle() + "'" +
            ", issueType='" + getIssueType() + "'" +
            ", severity='" + getSeverity() + "'" +
            ", status='" + getStatus() + "'" +
            ", notes='" + getNotes() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", resolvedAt='" + getResolvedAt() + "'" +
            ", farm=" + getFarm() +
            ", batch=" + getBatch() +
            ", room=" + getRoom() +
            ", reportedBy=" + getReportedBy() +
            "}";
    }
}
