package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.DeliveryStop} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DeliveryStopDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer stopOrder;

    @NotNull
    private DeliveryStatus status;

    @Lob
    private String address;

    private Instant plannedArrivalAt;

    private Instant deliveredAt;

    @Size(max = 500)
    private String proofImageUrl;

    @Lob
    private String notes;

    @NotNull
    private DistributionTripDTO trip;

    private SalesOrderDTO salesOrder;

    private CustomerDTO customer;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStopOrder() {
        return stopOrder;
    }

    public void setStopOrder(Integer stopOrder) {
        this.stopOrder = stopOrder;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Instant getPlannedArrivalAt() {
        return plannedArrivalAt;
    }

    public void setPlannedArrivalAt(Instant plannedArrivalAt) {
        this.plannedArrivalAt = plannedArrivalAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String getProofImageUrl() {
        return proofImageUrl;
    }

    public void setProofImageUrl(String proofImageUrl) {
        this.proofImageUrl = proofImageUrl;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public DistributionTripDTO getTrip() {
        return trip;
    }

    public void setTrip(DistributionTripDTO trip) {
        this.trip = trip;
    }

    public SalesOrderDTO getSalesOrder() {
        return salesOrder;
    }

    public void setSalesOrder(SalesOrderDTO salesOrder) {
        this.salesOrder = salesOrder;
    }

    public CustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryStopDTO)) {
            return false;
        }

        DeliveryStopDTO deliveryStopDTO = (DeliveryStopDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, deliveryStopDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DeliveryStopDTO{" +
            "id=" + getId() +
            ", stopOrder=" + getStopOrder() +
            ", status='" + getStatus() + "'" +
            ", address='" + getAddress() + "'" +
            ", plannedArrivalAt='" + getPlannedArrivalAt() + "'" +
            ", deliveredAt='" + getDeliveredAt() + "'" +
            ", proofImageUrl='" + getProofImageUrl() + "'" +
            ", notes='" + getNotes() + "'" +
            ", trip=" + getTrip() +
            ", salesOrder=" + getSalesOrder() +
            ", customer=" + getCustomer() +
            "}";
    }
}
