package com.mycotech.backend.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.MushroomStrain} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MushroomStrainDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String name;

    @Size(max = 120)
    private String species;

    @Size(max = 120)
    private String supplierName;

    @Size(max = 120)
    private String idealSubstrate;

    @Min(value = 0)
    private Integer expectedIncubationDays;

    @Min(value = 0)
    private Integer expectedFruitingDays;

    @Lob
    private String notes;

    private FarmDTO farm;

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

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getIdealSubstrate() {
        return idealSubstrate;
    }

    public void setIdealSubstrate(String idealSubstrate) {
        this.idealSubstrate = idealSubstrate;
    }

    public Integer getExpectedIncubationDays() {
        return expectedIncubationDays;
    }

    public void setExpectedIncubationDays(Integer expectedIncubationDays) {
        this.expectedIncubationDays = expectedIncubationDays;
    }

    public Integer getExpectedFruitingDays() {
        return expectedFruitingDays;
    }

    public void setExpectedFruitingDays(Integer expectedFruitingDays) {
        this.expectedFruitingDays = expectedFruitingDays;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MushroomStrainDTO)) {
            return false;
        }

        MushroomStrainDTO mushroomStrainDTO = (MushroomStrainDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, mushroomStrainDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MushroomStrainDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", species='" + getSpecies() + "'" +
            ", supplierName='" + getSupplierName() + "'" +
            ", idealSubstrate='" + getIdealSubstrate() + "'" +
            ", expectedIncubationDays=" + getExpectedIncubationDays() +
            ", expectedFruitingDays=" + getExpectedFruitingDays() +
            ", notes='" + getNotes() + "'" +
            ", farm=" + getFarm() +
            "}";
    }
}
