package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.DistributionTrip} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DistributionTripDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 80)
    private String tripCode;

    @Size(max = 160)
    private String routeName;

    @Size(max = 80)
    private String vehicleNumber;

    @Size(max = 120)
    private String driverName;

    @NotNull
    private DeliveryStatus status;

    @NotNull
    private Instant scheduledAt;

    private Instant startedAt;

    private Instant completedAt;

    @Lob
    private String notes;

    @NotNull
    private FarmDTO farm;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTripCode() {
        return tripCode;
    }

    public void setTripCode(String tripCode) {
        this.tripCode = tripCode;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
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
        if (!(o instanceof DistributionTripDTO)) {
            return false;
        }

        DistributionTripDTO distributionTripDTO = (DistributionTripDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, distributionTripDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DistributionTripDTO{" +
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
            ", farm=" + getFarm() +
            "}";
    }
}
