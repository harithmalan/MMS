package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.InventoryCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A InventoryItem.
 */
@Entity
@Table(name = "inventory_item")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 160)
    @Column(name = "name", length = 160, nullable = false)
    private String name;

    @Size(max = 80)
    @Column(name = "sku", length = 80)
    private String sku;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private InventoryCategory category;

    @NotNull
    @Size(max = 40)
    @Column(name = "unit", length = 40, nullable = false)
    private String unit;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "quantity_on_hand", precision = 21, scale = 2, nullable = false)
    private BigDecimal quantityOnHand;

    @DecimalMin(value = "0")
    @Column(name = "reorder_level", precision = 21, scale = 2)
    private BigDecimal reorderLevel;

    @Size(max = 120)
    @Column(name = "storage_location", length = 120)
    private String storageLocation;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private Supplier supplier;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public InventoryItem id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public InventoryItem name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return this.sku;
    }

    public InventoryItem sku(String sku) {
        this.setSku(sku);
        return this;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public InventoryCategory getCategory() {
        return this.category;
    }

    public InventoryItem category(InventoryCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(InventoryCategory category) {
        this.category = category;
    }

    public String getUnit() {
        return this.unit;
    }

    public InventoryItem unit(String unit) {
        this.setUnit(unit);
        return this;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getQuantityOnHand() {
        return this.quantityOnHand;
    }

    public InventoryItem quantityOnHand(BigDecimal quantityOnHand) {
        this.setQuantityOnHand(quantityOnHand);
        return this;
    }

    public void setQuantityOnHand(BigDecimal quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public BigDecimal getReorderLevel() {
        return this.reorderLevel;
    }

    public InventoryItem reorderLevel(BigDecimal reorderLevel) {
        this.setReorderLevel(reorderLevel);
        return this;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public String getStorageLocation() {
        return this.storageLocation;
    }

    public InventoryItem storageLocation(String storageLocation) {
        this.setStorageLocation(storageLocation);
        return this;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public LocalDate getExpiryDate() {
        return this.expiryDate;
    }

    public InventoryItem expiryDate(LocalDate expiryDate) {
        this.setExpiryDate(expiryDate);
        return this;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getActive() {
        return this.active;
    }

    public InventoryItem active(Boolean active) {
        this.setActive(active);
        return this;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public InventoryItem farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public Supplier getSupplier() {
        return this.supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public InventoryItem supplier(Supplier supplier) {
        this.setSupplier(supplier);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryItem)) {
            return false;
        }
        return getId() != null && getId().equals(((InventoryItem) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryItem{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", sku='" + getSku() + "'" +
            ", category='" + getCategory() + "'" +
            ", unit='" + getUnit() + "'" +
            ", quantityOnHand=" + getQuantityOnHand() +
            ", reorderLevel=" + getReorderLevel() +
            ", storageLocation='" + getStorageLocation() + "'" +
            ", expiryDate='" + getExpiryDate() + "'" +
            ", active='" + getActive() + "'" +
            "}";
    }
}
