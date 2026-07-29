package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.ScanResultStatus;
import com.mycotech.backend.domain.enumeration.ScanType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A ScanEvent.
 */
@Entity
@Table(name = "scan_event")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ScanEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "scan_type", nullable = false)
    private ScanType scanType;

    @Size(max = 160)
    @Column(name = "target_code", length = 160)
    private String targetCode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false)
    private ScanResultStatus resultStatus;

    @Size(max = 255)
    @Column(name = "result_message", length = 255)
    private String resultMessage;

    @Size(max = 500)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm", "room", "strain" }, allowSetters = true)
    private CultivationBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "farm", "supplier" }, allowSetters = true)
    private InventoryItem inventoryItem;

    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ScanEvent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getScannedAt() {
        return this.scannedAt;
    }

    public ScanEvent scannedAt(Instant scannedAt) {
        this.setScannedAt(scannedAt);
        return this;
    }

    public void setScannedAt(Instant scannedAt) {
        this.scannedAt = scannedAt;
    }

    public ScanType getScanType() {
        return this.scanType;
    }

    public ScanEvent scanType(ScanType scanType) {
        this.setScanType(scanType);
        return this;
    }

    public void setScanType(ScanType scanType) {
        this.scanType = scanType;
    }

    public String getTargetCode() {
        return this.targetCode;
    }

    public ScanEvent targetCode(String targetCode) {
        this.setTargetCode(targetCode);
        return this;
    }

    public void setTargetCode(String targetCode) {
        this.targetCode = targetCode;
    }

    public ScanResultStatus getResultStatus() {
        return this.resultStatus;
    }

    public ScanEvent resultStatus(ScanResultStatus resultStatus) {
        this.setResultStatus(resultStatus);
        return this;
    }

    public void setResultStatus(ScanResultStatus resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getResultMessage() {
        return this.resultMessage;
    }

    public ScanEvent resultMessage(String resultMessage) {
        this.setResultMessage(resultMessage);
        return this;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public ScanEvent imageUrl(String imageUrl) {
        this.setImageUrl(imageUrl);
        return this;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public ScanEvent farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public CultivationBatch getBatch() {
        return this.batch;
    }

    public void setBatch(CultivationBatch cultivationBatch) {
        this.batch = cultivationBatch;
    }

    public ScanEvent batch(CultivationBatch cultivationBatch) {
        this.setBatch(cultivationBatch);
        return this;
    }

    public InventoryItem getInventoryItem() {
        return this.inventoryItem;
    }

    public void setInventoryItem(InventoryItem inventoryItem) {
        this.inventoryItem = inventoryItem;
    }

    public ScanEvent inventoryItem(InventoryItem inventoryItem) {
        this.setInventoryItem(inventoryItem);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public ScanEvent createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ScanEvent)) {
            return false;
        }
        return getId() != null && getId().equals(((ScanEvent) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ScanEvent{" +
            "id=" + getId() +
            ", scannedAt='" + getScannedAt() + "'" +
            ", scanType='" + getScanType() + "'" +
            ", targetCode='" + getTargetCode() + "'" +
            ", resultStatus='" + getResultStatus() + "'" +
            ", resultMessage='" + getResultMessage() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            "}";
    }
}
