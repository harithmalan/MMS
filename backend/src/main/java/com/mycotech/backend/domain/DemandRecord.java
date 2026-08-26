package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.DemandSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A DemandRecord.
 */
@Entity
@Table(name = "demand_record")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DemandRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "demand_date", nullable = false)
    private LocalDate demandDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private DemandSource source;

    @Size(max = 120)
    @Column(name = "district", length = 120)
    private String district;

    @DecimalMin(value = "0")
    @Column(name = "expected_quantity_kg", precision = 21, scale = 2)
    private BigDecimal expectedQuantityKg;

    @DecimalMin(value = "0")
    @Column(name = "actual_quantity_kg", precision = 21, scale = 2)
    private BigDecimal actualQuantityKg;

    @DecimalMin(value = "0")
    @Column(name = "market_price", precision = 21, scale = 2)
    private BigDecimal marketPrice;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private Product product;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DemandRecord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDemandDate() {
        return this.demandDate;
    }

    public DemandRecord demandDate(LocalDate demandDate) {
        this.setDemandDate(demandDate);
        return this;
    }

    public void setDemandDate(LocalDate demandDate) {
        this.demandDate = demandDate;
    }

    public DemandSource getSource() {
        return this.source;
    }

    public DemandRecord source(DemandSource source) {
        this.setSource(source);
        return this;
    }

    public void setSource(DemandSource source) {
        this.source = source;
    }

    public String getDistrict() {
        return this.district;
    }

    public DemandRecord district(String district) {
        this.setDistrict(district);
        return this;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public BigDecimal getExpectedQuantityKg() {
        return this.expectedQuantityKg;
    }

    public DemandRecord expectedQuantityKg(BigDecimal expectedQuantityKg) {
        this.setExpectedQuantityKg(expectedQuantityKg);
        return this;
    }

    public void setExpectedQuantityKg(BigDecimal expectedQuantityKg) {
        this.expectedQuantityKg = expectedQuantityKg;
    }

    public BigDecimal getActualQuantityKg() {
        return this.actualQuantityKg;
    }

    public DemandRecord actualQuantityKg(BigDecimal actualQuantityKg) {
        this.setActualQuantityKg(actualQuantityKg);
        return this;
    }

    public void setActualQuantityKg(BigDecimal actualQuantityKg) {
        this.actualQuantityKg = actualQuantityKg;
    }

    public BigDecimal getMarketPrice() {
        return this.marketPrice;
    }

    public DemandRecord marketPrice(BigDecimal marketPrice) {
        this.setMarketPrice(marketPrice);
        return this;
    }

    public void setMarketPrice(BigDecimal marketPrice) {
        this.marketPrice = marketPrice;
    }

    public String getNotes() {
        return this.notes;
    }

    public DemandRecord notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public DemandRecord farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public DemandRecord product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandRecord)) {
            return false;
        }
        return getId() != null && getId().equals(((DemandRecord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandRecord{" +
            "id=" + getId() +
            ", demandDate='" + getDemandDate() + "'" +
            ", source='" + getSource() + "'" +
            ", district='" + getDistrict() + "'" +
            ", expectedQuantityKg=" + getExpectedQuantityKg() +
            ", actualQuantityKg=" + getActualQuantityKg() +
            ", marketPrice=" + getMarketPrice() +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
