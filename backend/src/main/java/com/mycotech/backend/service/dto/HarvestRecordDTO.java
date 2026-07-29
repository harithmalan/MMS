package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.HarvestGrade;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.HarvestRecord} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HarvestRecordDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant harvestedAt;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal quantityKg;

    @NotNull
    private HarvestGrade grade;

    @DecimalMin(value = "0")
    private BigDecimal wasteKg;

    @Lob
    private String notes;

    @NotNull
    private FarmDTO farm;

    @NotNull
    private CultivationBatchDTO batch;

    private ProductDTO product;

    private UserDTO recordedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getHarvestedAt() {
        return harvestedAt;
    }

    public void setHarvestedAt(Instant harvestedAt) {
        this.harvestedAt = harvestedAt;
    }

    public BigDecimal getQuantityKg() {
        return quantityKg;
    }

    public void setQuantityKg(BigDecimal quantityKg) {
        this.quantityKg = quantityKg;
    }

    public HarvestGrade getGrade() {
        return grade;
    }

    public void setGrade(HarvestGrade grade) {
        this.grade = grade;
    }

    public BigDecimal getWasteKg() {
        return wasteKg;
    }

    public void setWasteKg(BigDecimal wasteKg) {
        this.wasteKg = wasteKg;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    public UserDTO getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(UserDTO recordedBy) {
        this.recordedBy = recordedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HarvestRecordDTO)) {
            return false;
        }

        HarvestRecordDTO harvestRecordDTO = (HarvestRecordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, harvestRecordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "HarvestRecordDTO{" +
            "id=" + getId() +
            ", harvestedAt='" + getHarvestedAt() + "'" +
            ", quantityKg=" + getQuantityKg() +
            ", grade='" + getGrade() + "'" +
            ", wasteKg=" + getWasteKg() +
            ", notes='" + getNotes() + "'" +
            ", farm=" + getFarm() +
            ", batch=" + getBatch() +
            ", product=" + getProduct() +
            ", recordedBy=" + getRecordedBy() +
            "}";
    }
}
