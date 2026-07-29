package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.TaskPriority;
import com.mycotech.backend.domain.enumeration.TaskStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.FarmTask} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FarmTaskDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 160)
    private String title;

    @Lob
    private String description;

    @NotNull
    private TaskPriority priority;

    @NotNull
    private TaskStatus status;

    private Instant dueAt;

    private Instant completedAt;

    @NotNull
    private Instant createdAt;

    @NotNull
    private FarmDTO farm;

    private GrowingRoomDTO room;

    private CultivationBatchDTO batch;

    private UserDTO assignedTo;

    private UserDTO createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public GrowingRoomDTO getRoom() {
        return room;
    }

    public void setRoom(GrowingRoomDTO room) {
        this.room = room;
    }

    public CultivationBatchDTO getBatch() {
        return batch;
    }

    public void setBatch(CultivationBatchDTO batch) {
        this.batch = batch;
    }

    public UserDTO getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserDTO assignedTo) {
        this.assignedTo = assignedTo;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FarmTaskDTO)) {
            return false;
        }

        FarmTaskDTO farmTaskDTO = (FarmTaskDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, farmTaskDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FarmTaskDTO{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", priority='" + getPriority() + "'" +
            ", status='" + getStatus() + "'" +
            ", dueAt='" + getDueAt() + "'" +
            ", completedAt='" + getCompletedAt() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", farm=" + getFarm() +
            ", room=" + getRoom() +
            ", batch=" + getBatch() +
            ", assignedTo=" + getAssignedTo() +
            ", createdBy=" + getCreatedBy() +
            "}";
    }
}
