package com.mycotech.backend.domain;

import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A DistributionTrip.
 */
@Entity
@Table(name = "distribution_trip")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DistributionTrip implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 80)
    @Column(name = "trip_code", length = 80, nullable = false, unique = true)
    private String tripCode;

    @Size(max = 160)
    @Column(name = "route_name", length = 160)
    private String routeName;

    @Size(max = 80)
    @Column(name = "vehicle_number", length = 80)
    private String vehicleNumber;

    @Size(max = 120)
    @Column(name = "driver_name", length = 120)
    private String driverName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeliveryStatus status;

    @NotNull
    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DistributionTrip id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTripCode() {
        return this.tripCode;
    }

    public DistributionTrip tripCode(String tripCode) {
        this.setTripCode(tripCode);
        return this;
    }

    public void setTripCode(String tripCode) {
        this.tripCode = tripCode;
    }

    public String getRouteName() {
        return this.routeName;
    }

    public DistributionTrip routeName(String routeName) {
        this.setRouteName(routeName);
        return this;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getVehicleNumber() {
        return this.vehicleNumber;
    }

    public DistributionTrip vehicleNumber(String vehicleNumber) {
        this.setVehicleNumber(vehicleNumber);
        return this;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getDriverName() {
        return this.driverName;
    }

    public DistributionTrip driverName(String driverName) {
        this.setDriverName(driverName);
        return this;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public DeliveryStatus getStatus() {
        return this.status;
    }

    public DistributionTrip status(DeliveryStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public Instant getScheduledAt() {
        return this.scheduledAt;
    }

    public DistributionTrip scheduledAt(Instant scheduledAt) {
        this.setScheduledAt(scheduledAt);
        return this;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Instant getStartedAt() {
        return this.startedAt;
    }

    public DistributionTrip startedAt(Instant startedAt) {
        this.setStartedAt(startedAt);
        return this;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return this.completedAt;
    }

    public DistributionTrip completedAt(Instant completedAt) {
        this.setCompletedAt(completedAt);
        return this;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public String getNotes() {
        return this.notes;
    }

    public DistributionTrip notes(String notes) {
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

    public DistributionTrip farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DistributionTrip)) {
            return false;
        }
        return getId() != null && getId().equals(((DistributionTrip) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DistributionTrip{" +
            "id=" + getId() +
            ", tripCode='" + getTripCode() + "'" +
            ", routeName='" + getRouteName() + "'" +
            ", vehicleNumber='" + getVehicleNumber() + "'" +
            ", driverName='" + getDriverName() + "'" +
            ", status='" + getStatus() + "'" +
            ", scheduledAt='" + getScheduledAt() + "'" +
            ", startedAt='" + getStartedAt() + "'" +
            ", completedAt='" + getCompletedAt() + "'" +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
