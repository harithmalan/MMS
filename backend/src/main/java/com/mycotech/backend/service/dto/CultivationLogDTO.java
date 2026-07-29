package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.LogCategory;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.CultivationLog} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CultivationLogDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant loggedAt;

    @NotNull
    private LogCategory category;

    @NotNull
    @Size(max = 160)
    private String title;

    @Lob
    private String description;

    @Size(max = 120)
    private String temperatureNote;

    @Size(max = 120)
    private String humidityNote;

    @Size(max = 500)
    private String imageUrl;

    @NotNull
    private FarmDTO farm;

    private CultivationBatchDTO batch;

    private GrowingRoomDTO room;

    private UserDTO createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getLoggedAt() {
        return loggedAt;
    }

    public void setLoggedAt(Instant loggedAt) {
        this.loggedAt = loggedAt;
    }

    public LogCategory getCategory() {
        return category;
    }

    public void setCategory(LogCategory category) {
        this.category = category;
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

    public String getTemperatureNote() {
        return temperatureNote;
    }

    public void setTemperatureNote(String temperatureNote) {
        this.temperatureNote = temperatureNote;
    }

    public String getHumidityNote() {
        return humidityNote;
    }

    public void setHumidityNote(String humidityNote) {
        this.humidityNote = humidityNote;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
        if (!(o instanceof CultivationLogDTO)) {
            return false;
        }

        CultivationLogDTO cultivationLogDTO = (CultivationLogDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, cultivationLogDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CultivationLogDTO{" +
            "id=" + getId() +
            ", loggedAt='" + getLoggedAt() + "'" +
            ", category='" + getCategory() + "'" +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", temperatureNote='" + getTemperatureNote() + "'" +
            ", humidityNote='" + getHumidityNote() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", farm=" + getFarm() +
            ", batch=" + getBatch() +
            ", room=" + getRoom() +
            ", createdBy=" + getCreatedBy() +
            "}";
    }
}
