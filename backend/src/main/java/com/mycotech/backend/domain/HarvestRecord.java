package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.HarvestGrade;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A HarvestRecord.
 */
@Entity
@Table(name = "harvest_record")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HarvestRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "harvested_at", nullable = false)
    private Instant harvestedAt;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "quantity_kg", precision = 21, scale = 2, nullable = false)
    private BigDecimal quantityKg;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "grade", nullable = false)
    private HarvestGrade grade;

    @DecimalMin(value = "0")
    @Column(name = "waste_kg", precision = 21, scale = 2)
    private BigDecimal wasteKg;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "farm", "room", "strain" }, allowSetters = true)
    private CultivationBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private User recordedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public HarvestRecord id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getHarvestedAt() {
        return this.harvestedAt;
    }

    public HarvestRecord harvestedAt(Instant harvestedAt) {
        this.setHarvestedAt(harvestedAt);
        return this;
    }

    public void setHarvestedAt(Instant harvestedAt) {
        this.harvestedAt = harvestedAt;
    }

    public BigDecimal getQuantityKg() {
        return this.quantityKg;
    }

    public HarvestRecord quantityKg(BigDecimal quantityKg) {
        this.setQuantityKg(quantityKg);
        return this;
    }

    public void setQuantityKg(BigDecimal quantityKg) {
        this.quantityKg = quantityKg;
    }

    public HarvestGrade getGrade() {
        return this.grade;
    }

    public HarvestRecord grade(HarvestGrade grade) {
        this.setGrade(grade);
        return this;
    }

    public void setGrade(HarvestGrade grade) {
        this.grade = grade;
    }

    public BigDecimal getWasteKg() {
        return this.wasteKg;
    }

    public HarvestRecord wasteKg(BigDecimal wasteKg) {
        this.setWasteKg(wasteKg);
        return this;
    }

    public void setWasteKg(BigDecimal wasteKg) {
        this.wasteKg = wasteKg;
    }

    public String getNotes() {
        return this.notes;
    }

    public HarvestRecord notes(String notes) {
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

    public HarvestRecord farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public CultivationBatch getBatch() {
        return this.batch;
    }

    public void setBatch(CultivationBatch cultivationBatch) {
        this.batch = cultivationBatch;
    }

    public HarvestRecord batch(CultivationBatch cultivationBatch) {
        this.setBatch(cultivationBatch);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public HarvestRecord product(Product product) {
        this.setProduct(product);
        return this;
    }

    public User getRecordedBy() {
        return this.recordedBy;
    }

    public void setRecordedBy(User user) {
        this.recordedBy = user;
    }

    public HarvestRecord recordedBy(User user) {
        this.setRecordedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HarvestRecord)) {
            return false;
        }
        return getId() != null && getId().equals(((HarvestRecord) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "HarvestRecord{" +
            "id=" + getId() +
            ", harvestedAt='" + getHarvestedAt() + "'" +
            ", quantityKg=" + getQuantityKg() +
            ", grade='" + getGrade() + "'" +
            ", wasteKg=" + getWasteKg() +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
