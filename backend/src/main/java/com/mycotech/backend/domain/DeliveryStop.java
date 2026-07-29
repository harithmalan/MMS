package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A DeliveryStop.
 */
@Entity
@Table(name = "delivery_stop")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DeliveryStop implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeliveryStatus status;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "planned_arrival_at")
    private Instant plannedArrivalAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Size(max = 500)
    @Column(name = "proof_image_url", length = 500)
    private String proofImageUrl;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private DistributionTrip trip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm", "customer" }, allowSetters = true)
    private SalesOrder salesOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private Customer customer;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DeliveryStop id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStopOrder() {
        return this.stopOrder;
    }

    public DeliveryStop stopOrder(Integer stopOrder) {
        this.setStopOrder(stopOrder);
        return this;
    }

    public void setStopOrder(Integer stopOrder) {
        this.stopOrder = stopOrder;
    }

    public DeliveryStatus getStatus() {
        return this.status;
    }

    public DeliveryStop status(DeliveryStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public String getAddress() {
        return this.address;
    }

    public DeliveryStop address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Instant getPlannedArrivalAt() {
        return this.plannedArrivalAt;
    }

    public DeliveryStop plannedArrivalAt(Instant plannedArrivalAt) {
        this.setPlannedArrivalAt(plannedArrivalAt);
        return this;
    }

    public void setPlannedArrivalAt(Instant plannedArrivalAt) {
        this.plannedArrivalAt = plannedArrivalAt;
    }

    public Instant getDeliveredAt() {
        return this.deliveredAt;
    }

    public DeliveryStop deliveredAt(Instant deliveredAt) {
        this.setDeliveredAt(deliveredAt);
        return this;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String getProofImageUrl() {
        return this.proofImageUrl;
    }

    public DeliveryStop proofImageUrl(String proofImageUrl) {
        this.setProofImageUrl(proofImageUrl);
        return this;
    }

    public void setProofImageUrl(String proofImageUrl) {
        this.proofImageUrl = proofImageUrl;
    }

    public String getNotes() {
        return this.notes;
    }

    public DeliveryStop notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public DistributionTrip getTrip() {
        return this.trip;
    }

    public void setTrip(DistributionTrip distributionTrip) {
        this.trip = distributionTrip;
    }

    public DeliveryStop trip(DistributionTrip distributionTrip) {
        this.setTrip(distributionTrip);
        return this;
    }

    public SalesOrder getSalesOrder() {
        return this.salesOrder;
    }

    public void setSalesOrder(SalesOrder salesOrder) {
        this.salesOrder = salesOrder;
    }

    public DeliveryStop salesOrder(SalesOrder salesOrder) {
        this.setSalesOrder(salesOrder);
        return this;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public DeliveryStop customer(Customer customer) {
        this.setCustomer(customer);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryStop)) {
            return false;
        }
        return getId() != null && getId().equals(((DeliveryStop) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DeliveryStop{" +
            "id=" + getId() +
            ", stopOrder=" + getStopOrder() +
            ", status='" + getStatus() + "'" +
            ", address='" + getAddress() + "'" +
            ", plannedArrivalAt='" + getPlannedArrivalAt() + "'" +
            ", deliveredAt='" + getDeliveredAt() + "'" +
            ", proofImageUrl='" + getProofImageUrl() + "'" +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
