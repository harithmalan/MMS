package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.BatchStage;
import com.mycotech.backend.domain.enumeration.BatchStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.CultivationBatch} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CultivationBatchDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 60)
    private String code;

    @Size(max = 60)
    private String batchNumber;

    @NotNull
    private BatchStage stage;

    @NotNull
    private BatchStatus status;

    @NotNull
    private LocalDate startDate;

    private LocalDate expectedHarvestDate;

    private LocalDate completedDate;

    @DecimalMin(value = "0")
    private BigDecimal spawnWeightKg;

    @DecimalMin(value = "0")
    private BigDecimal substrateWeightKg;

    @DecimalMin(value = "0")
    private BigDecimal expectedYieldKg;

    @DecimalMin(value = "0")
    private BigDecimal actualYieldKg;

    @Lob
    private String notes;

    @NotNull
    private Instant createdAt;

    private Instant updatedAt;

    @NotNull
    private FarmDTO farm;

    private GrowingRoomDTO room;

    private MushroomStrainDTO strain;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public BatchStage getStage() {
        return stage;
    }

    public void setStage(BatchStage stage) {
        this.stage = stage;
    }

    public BatchStatus getStatus() {
        return status;
    }

    public void setStatus(BatchStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public BigDecimal getSpawnWeightKg() {
        return spawnWeightKg;
    }

    public void setSpawnWeightKg(BigDecimal spawnWeightKg) {
        this.spawnWeightKg = spawnWeightKg;
    }

    public BigDecimal getSubstrateWeightKg() {
        return substrateWeightKg;
    }

    public void setSubstrateWeightKg(BigDecimal substrateWeightKg) {
        this.substrateWeightKg = substrateWeightKg;
    }

    public BigDecimal getExpectedYieldKg() {
        return expectedYieldKg;
    }

    public void setExpectedYieldKg(BigDecimal expectedYieldKg) {
        this.expectedYieldKg = expectedYieldKg;
    }

    public BigDecimal getActualYieldKg() {
        return actualYieldKg;
    }

    public void setActualYieldKg(BigDecimal actualYieldKg) {
        this.actualYieldKg = actualYieldKg;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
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

    public MushroomStrainDTO getStrain() {
        return strain;
    }

    public void setStrain(MushroomStrainDTO strain) {
        this.strain = strain;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CultivationBatchDTO)) {
            return false;
        }

        CultivationBatchDTO cultivationBatchDTO = (CultivationBatchDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, cultivationBatchDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CultivationBatchDTO{" +
            "id=" + getId() +
            ", code='" + getCode() + "'" +
            ", batchNumber='" + getBatchNumber() + "'" +
            ", stage='" + getStage() + "'" +
            ", status='" + getStatus() + "'" +
            ", startDate='" + getStartDate() + "'" +
            ", expectedHarvestDate='" + getExpectedHarvestDate() + "'" +
            ", completedDate='" + getCompletedDate() + "'" +
            ", spawnWeightKg=" + getSpawnWeightKg() +
            ", substrateWeightKg=" + getSubstrateWeightKg() +
            ", expectedYieldKg=" + getExpectedYieldKg() +
            ", actualYieldKg=" + getActualYieldKg() +
            ", notes='" + getNotes() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            ", farm=" + getFarm() +
            ", room=" + getRoom() +
            ", strain=" + getStrain() +
            "}";
    }
}
