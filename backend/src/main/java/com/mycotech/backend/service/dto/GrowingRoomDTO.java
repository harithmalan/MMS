package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.RoomStatus;
import com.mycotech.backend.domain.enumeration.RoomType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.GrowingRoom} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GrowingRoomDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String name;

    @NotNull
    @Size(max = 40)
    private String code;

    @NotNull
    private RoomType roomType;

    @NotNull
    private RoomStatus status;

    @DecimalMin(value = "0")
    private BigDecimal areaSquareMeters;

    @Min(value = 0)
    private Integer rackCount;

    @DecimalMin(value = "0")
    private BigDecimal capacityKg;

    @Lob
    private String notes;

    @NotNull
    private Instant createdAt;

    @NotNull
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public BigDecimal getAreaSquareMeters() {
        return areaSquareMeters;
    }

    public void setAreaSquareMeters(BigDecimal areaSquareMeters) {
        this.areaSquareMeters = areaSquareMeters;
    }

    public Integer getRackCount() {
        return rackCount;
    }

    public void setRackCount(Integer rackCount) {
        this.rackCount = rackCount;
    }

    public BigDecimal getCapacityKg() {
        return capacityKg;
    }

    public void setCapacityKg(BigDecimal capacityKg) {
        this.capacityKg = capacityKg;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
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
        if (!(o instanceof GrowingRoomDTO)) {
            return false;
        }

        GrowingRoomDTO growingRoomDTO = (GrowingRoomDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, growingRoomDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GrowingRoomDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", code='" + getCode() + "'" +
            ", roomType='" + getRoomType() + "'" +
            ", status='" + getStatus() + "'" +
            ", areaSquareMeters=" + getAreaSquareMeters() +
            ", rackCount=" + getRackCount() +
            ", capacityKg=" + getCapacityKg() +
            ", notes='" + getNotes() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", farm=" + getFarm() +
            "}";
    }
}
