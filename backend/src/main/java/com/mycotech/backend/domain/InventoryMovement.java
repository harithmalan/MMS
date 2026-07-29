package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.InventoryMovementType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A InventoryMovement.
 */
@Entity
@Table(name = "inventory_movement")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryMovement implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false)
    private InventoryMovementType movementType;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "quantity", precision = 21, scale = 2, nullable = false)
    private BigDecimal quantity;

    @DecimalMin(value = "0")
    @Column(name = "unit_cost", precision = 21, scale = 2)
    private BigDecimal unitCost;

    @Size(max = 180)
    @Column(name = "reason", length = 180)
    private String reason;

    @NotNull
    @Column(name = "happened_at", nullable = false)
    private Instant happenedAt;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "farm", "supplier" }, allowSetters = true)
    private InventoryItem item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm", "room", "strain" }, allowSetters = true)
    private CultivationBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public InventoryMovement id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InventoryMovementType getMovementType() {
        return this.movementType;
    }

    public InventoryMovement movementType(InventoryMovementType movementType) {
        this.setMovementType(movementType);
        return this;
    }

    public void setMovementType(InventoryMovementType movementType) {
        this.movementType = movementType;
    }

    public BigDecimal getQuantity() {
        return this.quantity;
    }

    public InventoryMovement quantity(BigDecimal quantity) {
        this.setQuantity(quantity);
        return this;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCost() {
        return this.unitCost;
    }

    public InventoryMovement unitCost(BigDecimal unitCost) {
        this.setUnitCost(unitCost);
        return this;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public String getReason() {
        return this.reason;
    }

    public InventoryMovement reason(String reason) {
        this.setReason(reason);
        return this;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getHappenedAt() {
        return this.happenedAt;
    }

    public InventoryMovement happenedAt(Instant happenedAt) {
        this.setHappenedAt(happenedAt);
        return this;
    }

    public void setHappenedAt(Instant happenedAt) {
        this.happenedAt = happenedAt;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public InventoryMovement farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public InventoryItem getItem() {
        return this.item;
    }

    public void setItem(InventoryItem inventoryItem) {
        this.item = inventoryItem;
    }

    public InventoryMovement item(InventoryItem inventoryItem) {
        this.setItem(inventoryItem);
        return this;
    }

    public CultivationBatch getBatch() {
        return this.batch;
    }

    public void setBatch(CultivationBatch cultivationBatch) {
        this.batch = cultivationBatch;
    }

    public InventoryMovement batch(CultivationBatch cultivationBatch) {
        this.setBatch(cultivationBatch);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public InventoryMovement createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryMovement)) {
            return false;
        }
        return getId() != null && getId().equals(((InventoryMovement) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryMovement{" +
            "id=" + getId() +
            ", movementType='" + getMovementType() + "'" +
            ", quantity=" + getQuantity() +
            ", unitCost=" + getUnitCost() +
            ", reason='" + getReason() + "'" +
            ", happenedAt='" + getHappenedAt() + "'" +
            "}";
    }
}
