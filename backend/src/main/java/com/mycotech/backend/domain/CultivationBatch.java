package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.BatchStage;
import com.mycotech.backend.domain.enumeration.BatchStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * A CultivationBatch.
 */
@Entity
@Table(name = "cultivation_batch")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CultivationBatch implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 60)
    @Column(name = "code", length = 60, nullable = false, unique = true)
    private String code;

    @Size(max = 60)
    @Column(name = "batch_number", length = 60)
    private String batchNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false)
    private BatchStage stage;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BatchStatus status;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "expected_harvest_date")
    private LocalDate expectedHarvestDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @DecimalMin(value = "0")
    @Column(name = "spawn_weight_kg", precision = 21, scale = 2)
    private BigDecimal spawnWeightKg;

    @DecimalMin(value = "0")
    @Column(name = "substrate_weight_kg", precision = 21, scale = 2)
    private BigDecimal substrateWeightKg;

    @DecimalMin(value = "0")
    @Column(name = "expected_yield_kg", precision = 21, scale = 2)
    private BigDecimal expectedYieldKg;

    @DecimalMin(value = "0")
    @Column(name = "actual_yield_kg", precision = 21, scale = 2)
    private BigDecimal actualYieldKg;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private GrowingRoom room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private MushroomStrain strain;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public CultivationBatch id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return this.code;
    }

    public CultivationBatch code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getBatchNumber() {
        return this.batchNumber;
    }

    public CultivationBatch batchNumber(String batchNumber) {
        this.setBatchNumber(batchNumber);
        return this;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public BatchStage getStage() {
        return this.stage;
    }

    public CultivationBatch stage(BatchStage stage) {
        this.setStage(stage);
        return this;
    }

    public void setStage(BatchStage stage) {
        this.stage = stage;
    }

    public BatchStatus getStatus() {
        return this.status;
    }

    public CultivationBatch status(BatchStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(BatchStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public CultivationBatch startDate(LocalDate startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpectedHarvestDate() {
        return this.expectedHarvestDate;
    }

    public CultivationBatch expectedHarvestDate(LocalDate expectedHarvestDate) {
        this.setExpectedHarvestDate(expectedHarvestDate);
        return this;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public LocalDate getCompletedDate() {
        return this.completedDate;
    }

    public CultivationBatch completedDate(LocalDate completedDate) {
        this.setCompletedDate(completedDate);
        return this;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public BigDecimal getSpawnWeightKg() {
        return this.spawnWeightKg;
    }

    public CultivationBatch spawnWeightKg(BigDecimal spawnWeightKg) {
        this.setSpawnWeightKg(spawnWeightKg);
        return this;
    }

    public void setSpawnWeightKg(BigDecimal spawnWeightKg) {
        this.spawnWeightKg = spawnWeightKg;
    }

    public BigDecimal getSubstrateWeightKg() {
        return this.substrateWeightKg;
    }

    public CultivationBatch substrateWeightKg(BigDecimal substrateWeightKg) {
        this.setSubstrateWeightKg(substrateWeightKg);
        return this;
    }

    public void setSubstrateWeightKg(BigDecimal substrateWeightKg) {
        this.substrateWeightKg = substrateWeightKg;
    }

    public BigDecimal getExpectedYieldKg() {
        return this.expectedYieldKg;
    }

    public CultivationBatch expectedYieldKg(BigDecimal expectedYieldKg) {
        this.setExpectedYieldKg(expectedYieldKg);
        return this;
    }

    public void setExpectedYieldKg(BigDecimal expectedYieldKg) {
        this.expectedYieldKg = expectedYieldKg;
    }

    public BigDecimal getActualYieldKg() {
        return this.actualYieldKg;
    }

    public CultivationBatch actualYieldKg(BigDecimal actualYieldKg) {
        this.setActualYieldKg(actualYieldKg);
        return this;
    }

    public void setActualYieldKg(BigDecimal actualYieldKg) {
        this.actualYieldKg = actualYieldKg;
    }

    public String getNotes() {
        return this.notes;
    }

    public CultivationBatch notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public CultivationBatch createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public CultivationBatch updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public CultivationBatch farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public GrowingRoom getRoom() {
        return this.room;
    }

    public void setRoom(GrowingRoom growingRoom) {
        this.room = growingRoom;
    }

    public CultivationBatch room(GrowingRoom growingRoom) {
        this.setRoom(growingRoom);
        return this;
    }

    public MushroomStrain getStrain() {
        return this.strain;
    }

    public void setStrain(MushroomStrain mushroomStrain) {
        this.strain = mushroomStrain;
    }

    public CultivationBatch strain(MushroomStrain mushroomStrain) {
        this.setStrain(mushroomStrain);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CultivationBatch)) {
            return false;
        }
        return getId() != null && getId().equals(((CultivationBatch) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CultivationBatch{" +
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
            "}";
    }
}
