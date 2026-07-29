package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.OrderStatus;
import com.mycotech.backend.domain.enumeration.PaymentStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.SalesOrder} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SalesOrderDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 80)
    private String orderNumber;

    @NotNull
    private OrderStatus status;

    @NotNull
    private PaymentStatus paymentStatus;

    @Size(max = 80)
    private String channel;

    @NotNull
    private Instant orderedAt;

    private LocalDate requestedDeliveryDate;

    @DecimalMin(value = "0")
    private BigDecimal subtotalAmount;

    @DecimalMin(value = "0")
    private BigDecimal discountAmount;

    @DecimalMin(value = "0")
    private BigDecimal totalAmount;

    @Lob
    private String notes;

    @NotNull
    private FarmDTO farm;

    @NotNull
    private CustomerDTO customer;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public Instant getOrderedAt() {
        return orderedAt;
    }

    public void setOrderedAt(Instant orderedAt) {
        this.orderedAt = orderedAt;
    }

    public LocalDate getRequestedDeliveryDate() {
        return requestedDeliveryDate;
    }

    public void setRequestedDeliveryDate(LocalDate requestedDeliveryDate) {
        this.requestedDeliveryDate = requestedDeliveryDate;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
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
        if (!(o instanceof SalesOrderDTO)) {
            return false;
        }

        SalesOrderDTO salesOrderDTO = (SalesOrderDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, salesOrderDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SalesOrderDTO{" +
            "id=" + getId() +
            ", orderNumber='" + getOrderNumber() + "'" +
            ", status='" + getStatus() + "'" +
            ", paymentStatus='" + getPaymentStatus() + "'" +
            ", channel='" + getChannel() + "'" +
            ", orderedAt='" + getOrderedAt() + "'" +
            ", requestedDeliveryDate='" + getRequestedDeliveryDate() + "'" +
            ", subtotalAmount=" + getSubtotalAmount() +
            ", discountAmount=" + getDiscountAmount() +
            ", totalAmount=" + getTotalAmount() +
            ", notes='" + getNotes() + "'" +
            ", farm=" + getFarm() +
            ", customer=" + getCustomer() +
            "}";
    }
}
