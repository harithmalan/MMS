package com.mycotech.backend.service.dto;

import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.DailySummary} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DailySummaryDTO implements Serializable {

    private Long id;

    @NotNull
    private LocalDate summaryDate;

    @DecimalMin(value = "0")
    private BigDecimal totalHarvestKg;

    @DecimalMin(value = "0")
    private BigDecimal totalSalesAmount;

    @Min(value = 0)
    private Integer activeBatchCount;

    @Min(value = 0)
    private Integer openIssueCount;

    @Min(value = 0)
    private Integer completedTaskCount;

    @Min(value = 0)
    private Integer lowStockItemCount;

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

    public LocalDate getSummaryDate() {
        return summaryDate;
    }

    public void setSummaryDate(LocalDate summaryDate) {
        this.summaryDate = summaryDate;
    }

    public BigDecimal getTotalHarvestKg() {
        return totalHarvestKg;
    }

    public void setTotalHarvestKg(BigDecimal totalHarvestKg) {
        this.totalHarvestKg = totalHarvestKg;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public Integer getActiveBatchCount() {
        return activeBatchCount;
    }

    public void setActiveBatchCount(Integer activeBatchCount) {
        this.activeBatchCount = activeBatchCount;
    }

    public Integer getOpenIssueCount() {
        return openIssueCount;
    }

    public void setOpenIssueCount(Integer openIssueCount) {
        this.openIssueCount = openIssueCount;
    }

    public Integer getCompletedTaskCount() {
        return completedTaskCount;
    }

    public void setCompletedTaskCount(Integer completedTaskCount) {
        this.completedTaskCount = completedTaskCount;
    }

    public Integer getLowStockItemCount() {
        return lowStockItemCount;
    }

    public void setLowStockItemCount(Integer lowStockItemCount) {
        this.lowStockItemCount = lowStockItemCount;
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
        if (!(o instanceof DailySummaryDTO)) {
            return false;
        }

        DailySummaryDTO dailySummaryDTO = (DailySummaryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, dailySummaryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DailySummaryDTO{" +
            "id=" + getId() +
            ", summaryDate='" + getSummaryDate() + "'" +
            ", totalHarvestKg=" + getTotalHarvestKg() +
            ", totalSalesAmount=" + getTotalSalesAmount() +
            ", activeBatchCount=" + getActiveBatchCount() +
            ", openIssueCount=" + getOpenIssueCount() +
            ", completedTaskCount=" + getCompletedTaskCount() +
            ", lowStockItemCount=" + getLowStockItemCount() +
            ", notes='" + getNotes() + "'" +
            ", farm=" + getFarm() +
            "}";
    }
}
