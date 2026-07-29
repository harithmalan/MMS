package com.mycotech.backend.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;

/**
 * A MushroomStrain.
 */
@Entity
@Table(name = "mushroom_strain")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MushroomStrain implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 120)
    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Size(max = 120)
    @Column(name = "species", length = 120)
    private String species;

    @Size(max = 120)
    @Column(name = "supplier_name", length = 120)
    private String supplierName;

    @Size(max = 120)
    @Column(name = "ideal_substrate", length = 120)
    private String idealSubstrate;

    @Min(value = 0)
    @Column(name = "expected_incubation_days")
    private Integer expectedIncubationDays;

    @Min(value = 0)
    @Column(name = "expected_fruiting_days")
    private Integer expectedFruitingDays;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    private Farm farm;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public MushroomStrain id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public MushroomStrain name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return this.species;
    }

    public MushroomStrain species(String species) {
        this.setSpecies(species);
        return this;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getSupplierName() {
        return this.supplierName;
    }

    public MushroomStrain supplierName(String supplierName) {
        this.setSupplierName(supplierName);
        return this;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getIdealSubstrate() {
        return this.idealSubstrate;
    }

    public MushroomStrain idealSubstrate(String idealSubstrate) {
        this.setIdealSubstrate(idealSubstrate);
        return this;
    }

    public void setIdealSubstrate(String idealSubstrate) {
        this.idealSubstrate = idealSubstrate;
    }

    public Integer getExpectedIncubationDays() {
        return this.expectedIncubationDays;
    }

    public MushroomStrain expectedIncubationDays(Integer expectedIncubationDays) {
        this.setExpectedIncubationDays(expectedIncubationDays);
        return this;
    }

    public void setExpectedIncubationDays(Integer expectedIncubationDays) {
        this.expectedIncubationDays = expectedIncubationDays;
    }

    public Integer getExpectedFruitingDays() {
        return this.expectedFruitingDays;
    }

    public MushroomStrain expectedFruitingDays(Integer expectedFruitingDays) {
        this.setExpectedFruitingDays(expectedFruitingDays);
        return this;
    }

    public void setExpectedFruitingDays(Integer expectedFruitingDays) {
        this.expectedFruitingDays = expectedFruitingDays;
    }

    public String getNotes() {
        return this.notes;
    }

    public MushroomStrain notes(String notes) {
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

    public MushroomStrain farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MushroomStrain)) {
            return false;
        }
        return getId() != null && getId().equals(((MushroomStrain) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MushroomStrain{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", species='" + getSpecies() + "'" +
            ", supplierName='" + getSupplierName() + "'" +
            ", idealSubstrate='" + getIdealSubstrate() + "'" +
            ", expectedIncubationDays=" + getExpectedIncubationDays() +
            ", expectedFruitingDays=" + getExpectedFruitingDays() +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
