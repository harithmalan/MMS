package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.IssueSeverity;
import com.mycotech.backend.domain.enumeration.IssueStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A BatchIssue.
 */
@Entity
@Table(name = "batch_issue")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BatchIssue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @NotNull
    @Size(max = 160)
    @Column(name = "title", length = 160, nullable = false)
    private String title;

    @Size(max = 80)
    @Column(name = "issue_type", length = 80)
    private String issueType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private IssueSeverity severity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private IssueStatus status;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Size(max = 500)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm", "room", "strain" }, allowSetters = true)
    private CultivationBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private GrowingRoom room;

    @ManyToOne(fetch = FetchType.LAZY)
    private User reportedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public BatchIssue id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getDetectedAt() {
        return this.detectedAt;
    }

    public BatchIssue detectedAt(Instant detectedAt) {
        this.setDetectedAt(detectedAt);
        return this;
    }

    public void setDetectedAt(Instant detectedAt) {
        this.detectedAt = detectedAt;
    }

    public String getTitle() {
        return this.title;
    }

    public BatchIssue title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIssueType() {
        return this.issueType;
    }

    public BatchIssue issueType(String issueType) {
        this.setIssueType(issueType);
        return this;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public IssueSeverity getSeverity() {
        return this.severity;
    }

    public BatchIssue severity(IssueSeverity severity) {
        this.setSeverity(severity);
        return this;
    }

    public void setSeverity(IssueSeverity severity) {
        this.severity = severity;
    }

    public IssueStatus getStatus() {
        return this.status;
    }

    public BatchIssue status(IssueStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return this.notes;
    }

    public BatchIssue notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public BatchIssue imageUrl(String imageUrl) {
        this.setImageUrl(imageUrl);
        return this;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Instant getResolvedAt() {
        return this.resolvedAt;
    }

    public BatchIssue resolvedAt(Instant resolvedAt) {
        this.setResolvedAt(resolvedAt);
        return this;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public BatchIssue farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public CultivationBatch getBatch() {
        return this.batch;
    }

    public void setBatch(CultivationBatch cultivationBatch) {
        this.batch = cultivationBatch;
    }

    public BatchIssue batch(CultivationBatch cultivationBatch) {
        this.setBatch(cultivationBatch);
        return this;
    }

    public GrowingRoom getRoom() {
        return this.room;
    }

    public void setRoom(GrowingRoom growingRoom) {
        this.room = growingRoom;
    }

    public BatchIssue room(GrowingRoom growingRoom) {
        this.setRoom(growingRoom);
        return this;
    }

    public User getReportedBy() {
        return this.reportedBy;
    }

    public void setReportedBy(User user) {
        this.reportedBy = user;
    }

    public BatchIssue reportedBy(User user) {
        this.setReportedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BatchIssue)) {
            return false;
        }
        return getId() != null && getId().equals(((BatchIssue) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "BatchIssue{" +
            "id=" + getId() +
            ", detectedAt='" + getDetectedAt() + "'" +
            ", title='" + getTitle() + "'" +
            ", issueType='" + getIssueType() + "'" +
            ", severity='" + getSeverity() + "'" +
            ", status='" + getStatus() + "'" +
            ", notes='" + getNotes() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", resolvedAt='" + getResolvedAt() + "'" +
            "}";
    }
}
