package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.InventoryMovementType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.InventoryMovement} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryMovementDTO implements Serializable {

    private Long id;

    @NotNull
    private InventoryMovementType movementType;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal quantity;

    @DecimalMin(value = "0")
    private BigDecimal unitCost;

    @Size(max = 180)
    private String reason;

    @NotNull
    private Instant happenedAt;

    @NotNull
    private FarmDTO farm;

    @NotNull
    private InventoryItemDTO item;

    private CultivationBatchDTO batch;

    private UserDTO createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InventoryMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(InventoryMovementType movementType) {
        this.movementType = movementType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getHappenedAt() {
        return happenedAt;
    }

    public void setHappenedAt(Instant happenedAt) {
        this.happenedAt = happenedAt;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public InventoryItemDTO getItem() {
        return item;
    }

    public void setItem(InventoryItemDTO item) {
        this.item = item;
    }

    public CultivationBatchDTO getBatch() {
        return batch;
    }

    public void setBatch(CultivationBatchDTO batch) {
        this.batch = batch;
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
        if (!(o instanceof InventoryMovementDTO)) {
            return false;
        }

        InventoryMovementDTO inventoryMovementDTO = (InventoryMovementDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, inventoryMovementDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryMovementDTO{" +
            "id=" + getId() +
            ", movementType='" + getMovementType() + "'" +
            ", quantity=" + getQuantity() +
            ", unitCost=" + getUnitCost() +
            ", reason='" + getReason() + "'" +
            ", happenedAt='" + getHappenedAt() + "'" +
            ", farm=" + getFarm() +
            ", item=" + getItem() +
            ", batch=" + getBatch() +
            ", createdBy=" + getCreatedBy() +
            "}";
    }
}
