package com.mycotech.backend.domain;

import com.mycotech.backend.domain.enumeration.RoomStatus;
import com.mycotech.backend.domain.enumeration.RoomType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A GrowingRoom.
 */
@Entity
@Table(name = "growing_room")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GrowingRoom implements Serializable {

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

    @NotNull
    @Size(max = 40)
    @Column(name = "code", length = 40, nullable = false)
    private String code;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false)
    private RoomType roomType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RoomStatus status;

    @DecimalMin(value = "0")
    @Column(name = "area_square_meters", precision = 21, scale = 2)
    private BigDecimal areaSquareMeters;

    @Min(value = 0)
    @Column(name = "rack_count")
    private Integer rackCount;

    @DecimalMin(value = "0")
    @Column(name = "capacity_kg", precision = 21, scale = 2)
    private BigDecimal capacityKg;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public GrowingRoom id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public GrowingRoom name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return this.code;
    }

    public GrowingRoom code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public RoomType getRoomType() {
        return this.roomType;
    }

    public GrowingRoom roomType(RoomType roomType) {
        this.setRoomType(roomType);
        return this;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public RoomStatus getStatus() {
        return this.status;
    }

    public GrowingRoom status(RoomStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public BigDecimal getAreaSquareMeters() {
        return this.areaSquareMeters;
    }

    public GrowingRoom areaSquareMeters(BigDecimal areaSquareMeters) {
        this.setAreaSquareMeters(areaSquareMeters);
        return this;
    }

    public void setAreaSquareMeters(BigDecimal areaSquareMeters) {
        this.areaSquareMeters = areaSquareMeters;
    }

    public Integer getRackCount() {
        return this.rackCount;
    }

    public GrowingRoom rackCount(Integer rackCount) {
        this.setRackCount(rackCount);
        return this;
    }

    public void setRackCount(Integer rackCount) {
        this.rackCount = rackCount;
    }

    public BigDecimal getCapacityKg() {
        return this.capacityKg;
    }

    public GrowingRoom capacityKg(BigDecimal capacityKg) {
        this.setCapacityKg(capacityKg);
        return this;
    }

    public void setCapacityKg(BigDecimal capacityKg) {
        this.capacityKg = capacityKg;
    }

    public String getNotes() {
        return this.notes;
    }

    public GrowingRoom notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public GrowingRoom createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public GrowingRoom farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GrowingRoom)) {
            return false;
        }
        return getId() != null && getId().equals(((GrowingRoom) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GrowingRoom{" +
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
            "}";
    }
}
