package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.ScanResultStatus;
import com.mycotech.backend.domain.enumeration.ScanType;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.ScanEvent} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ScanEventDTO implements Serializable {

    private Long id;

    @NotNull
    private Instant scannedAt;

    @NotNull
    private ScanType scanType;

    @Size(max = 160)
    private String targetCode;

    @NotNull
    private ScanResultStatus resultStatus;

    @Size(max = 255)
    private String resultMessage;

    @Size(max = 500)
    private String imageUrl;

    @NotNull
    private FarmDTO farm;

    private CultivationBatchDTO batch;

    private InventoryItemDTO inventoryItem;

    private UserDTO createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(Instant scannedAt) {
        this.scannedAt = scannedAt;
    }

    public ScanType getScanType() {
        return scanType;
    }

    public void setScanType(ScanType scanType) {
        this.scanType = scanType;
    }

    public String getTargetCode() {
        return targetCode;
    }

    public void setTargetCode(String targetCode) {
        this.targetCode = targetCode;
    }

    public ScanResultStatus getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(ScanResultStatus resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public CultivationBatchDTO getBatch() {
        return batch;
    }

    public void setBatch(CultivationBatchDTO batch) {
        this.batch = batch;
    }

    public InventoryItemDTO getInventoryItem() {
        return inventoryItem;
    }

    public void setInventoryItem(InventoryItemDTO inventoryItem) {
        this.inventoryItem = inventoryItem;
    }

    public UserDTO getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserDTO createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ScanEventDTO)) {
            return false;
        }

        ScanEventDTO scanEventDTO = (ScanEventDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, scanEventDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ScanEventDTO{" +
            "id=" + getId() +
            ", scannedAt='" + getScannedAt() + "'" +
            ", scanType='" + getScanType() + "'" +
            ", targetCode='" + getTargetCode() + "'" +
            ", resultStatus='" + getResultStatus() + "'" +
            ", resultMessage='" + getResultMessage() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            ", farm=" + getFarm() +
            ", batch=" + getBatch() +
            ", inventoryItem=" + getInventoryItem() +
            ", createdBy=" + getCreatedBy() +
            "}";
    }
}
