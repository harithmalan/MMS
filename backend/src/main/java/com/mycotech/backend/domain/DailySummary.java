package com.mycotech.backend.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A DailySummary.
 */
@Entity
@Table(name = "daily_summary")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DailySummary implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "summary_date", nullable = false)
    private LocalDate summaryDate;

    @DecimalMin(value = "0")
    @Column(name = "total_harvest_kg", precision = 21, scale = 2)
    private BigDecimal totalHarvestKg;

    @DecimalMin(value = "0")
    @Column(name = "total_sales_amount", precision = 21, scale = 2)
    private BigDecimal totalSalesAmount;

    @Min(value = 0)
    @Column(name = "active_batch_count")
    private Integer activeBatchCount;

    @Min(value = 0)
    @Column(name = "open_issue_count")
    private Integer openIssueCount;

    @Min(value = 0)
    @Column(name = "completed_task_count")
    private Integer completedTaskCount;

    @Min(value = 0)
    @Column(name = "low_stock_item_count")
    private Integer lowStockItemCount;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DailySummary id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getSummaryDate() {
        return this.summaryDate;
    }

    public DailySummary summaryDate(LocalDate summaryDate) {
        this.setSummaryDate(summaryDate);
        return this;
    }

    public void setSummaryDate(LocalDate summaryDate) {
        this.summaryDate = summaryDate;
    }

    public BigDecimal getTotalHarvestKg() {
        return this.totalHarvestKg;
    }

    public DailySummary totalHarvestKg(BigDecimal totalHarvestKg) {
        this.setTotalHarvestKg(totalHarvestKg);
        return this;
    }

    public void setTotalHarvestKg(BigDecimal totalHarvestKg) {
        this.totalHarvestKg = totalHarvestKg;
    }

    public BigDecimal getTotalSalesAmount() {
        return this.totalSalesAmount;
    }

    public DailySummary totalSalesAmount(BigDecimal totalSalesAmount) {
        this.setTotalSalesAmount(totalSalesAmount);
        return this;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public Integer getActiveBatchCount() {
        return this.activeBatchCount;
    }

    public DailySummary activeBatchCount(Integer activeBatchCount) {
        this.setActiveBatchCount(activeBatchCount);
        return this;
    }

    public void setActiveBatchCount(Integer activeBatchCount) {
        this.activeBatchCount = activeBatchCount;
    }

    public Integer getOpenIssueCount() {
        return this.openIssueCount;
    }

    public DailySummary openIssueCount(Integer openIssueCount) {
        this.setOpenIssueCount(openIssueCount);
        return this;
    }

    public void setOpenIssueCount(Integer openIssueCount) {
        this.openIssueCount = openIssueCount;
    }

    public Integer getCompletedTaskCount() {
        return this.completedTaskCount;
    }

    public DailySummary completedTaskCount(Integer completedTaskCount) {
        this.setCompletedTaskCount(completedTaskCount);
        return this;
    }

    public void setCompletedTaskCount(Integer completedTaskCount) {
        this.completedTaskCount = completedTaskCount;
    }

    public Integer getLowStockItemCount() {
        return this.lowStockItemCount;
    }

    public DailySummary lowStockItemCount(Integer lowStockItemCount) {
        this.setLowStockItemCount(lowStockItemCount);
        return this;
    }

    public void setLowStockItemCount(Integer lowStockItemCount) {
        this.lowStockItemCount = lowStockItemCount;
    }

    public String getNotes() {
        return this.notes;
    }

    public DailySummary notes(String notes) {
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

    public DailySummary farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DailySummary)) {
            return false;
        }
        return getId() != null && getId().equals(((DailySummary) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DailySummary{" +
            "id=" + getId() +
            ", summaryDate='" + getSummaryDate() + "'" +
            ", totalHarvestKg=" + getTotalHarvestKg() +
            ", totalSalesAmount=" + getTotalSalesAmount() +
            ", activeBatchCount=" + getActiveBatchCount() +
            ", openIssueCount=" + getOpenIssueCount() +
            ", completedTaskCount=" + getCompletedTaskCount() +
            ", lowStockItemCount=" + getLowStockItemCount() +
            ", notes='" + getNotes() + "'" +
            "}";
    }
}
