package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.InventoryCategory;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.InventoryItem} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InventoryItemDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 160)
    private String name;

    @Size(max = 80)
    private String sku;

    @NotNull
    private InventoryCategory category;

    @NotNull
    @Size(max = 40)
    private String unit;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal quantityOnHand;

    @DecimalMin(value = "0")
    private BigDecimal reorderLevel;

    @Size(max = 120)
    private String storageLocation;

    private LocalDate expiryDate;

    @NotNull
    private Boolean active;

    @NotNull
    private FarmDTO farm;

    private SupplierDTO supplier;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public InventoryCategory getCategory() {
        return category;
    }

    public void setCategory(InventoryCategory category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(BigDecimal quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public SupplierDTO getSupplier() {
        return supplier;
    }

    public void setSupplier(SupplierDTO supplier) {
        this.supplier = supplier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryItemDTO)) {
            return false;
        }

        InventoryItemDTO inventoryItemDTO = (InventoryItemDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, inventoryItemDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InventoryItemDTO{" +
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
            ", farm=" + getFarm() +
            ", supplier=" + getSupplier() +
            "}";
    }
}
