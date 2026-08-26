package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.DemandSource;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.DemandRecord} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandRecordDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate demandDate;

    @NotNull
    private DemandSource source;

    @Size(max = 120)
    private String district;

    @DecimalMin(value = "0")
    private BigDecimal expectedQuantityKg;

    @DecimalMin(value = "0")
    private BigDecimal actualQuantityKg;

    @DecimalMin(value = "0")
    private BigDecimal marketPrice;

    @Lob
    private String notes;

    @NotNull
    private FarmDTO farm;

    private ProductDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDemandDate() {
        return demandDate;
    }

    public void setDemandDate(LocalDate demandDate) {
        this.demandDate = demandDate;
    }

    public DemandSource getSource() {
        return source;
    }

    public void setSource(DemandSource source) {
        this.source = source;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public BigDecimal getExpectedQuantityKg() {
        return expectedQuantityKg;
    }

    public void setExpectedQuantityKg(BigDecimal expectedQuantityKg) {
        this.expectedQuantityKg = expectedQuantityKg;
    }

    public BigDecimal getActualQuantityKg() {
        return actualQuantityKg;
    }

    public void setActualQuantityKg(BigDecimal actualQuantityKg) {
        this.actualQuantityKg = actualQuantityKg;
    }

    public BigDecimal getMarketPrice() {
        return marketPrice;
    }

    public void setMarketPrice(BigDecimal marketPrice) {
        this.marketPrice = marketPrice;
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

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandRecordDTO)) {
            return false;
        }

        DemandRecordDTO demandRecordDTO = (DemandRecordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, demandRecordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandRecordDTO{" +
            "id=" + getId() +
            ", demandDate='" + getDemandDate() + "'" +
            ", source='" + getSource() + "'" +
            ", district='" + getDistrict() + "'" +
            ", expectedQuantityKg=" + getExpectedQuantityKg() +
            ", actualQuantityKg=" + getActualQuantityKg() +
            ", marketPrice=" + getMarketPrice() +
            ", notes='" + getNotes() + "'" +
            ", farm=" + getFarm() +
            ", product=" + getProduct() +
            "}";
    }
}
