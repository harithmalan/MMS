package com.mycotech.backend.domain;

import com.mycotech.backend.domain.enumeration.DatasetType;
import com.mycotech.backend.domain.enumeration.ImportStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A DatasetFile.
 */
@Entity
@Table(name = "dataset_file")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DatasetFile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "file_name", length = 255, nullable = false)
    private String fileName;

    @NotNull
    @Size(max = 500)
    @Column(name = "storage_path", length = 500, nullable = false)
    private String storagePath;

    @Size(max = 120)
    @Column(name = "content_type", length = 120)
    private String contentType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "dataset_type", nullable = false)
    private DatasetType datasetType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ImportStatus status;

    @Min(value = 0L)
    @Column(name = "row_count")
    private Long rowCount;

    @NotNull
    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    @Column(name = "imported_at")
    private Instant importedAt;

    @Column(name = "error_summary", columnDefinition = "TEXT")
    private String errorSummary;

    @ManyToOne(optional = false)
    @NotNull
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    private User uploadedBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DatasetFile id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return this.fileName;
    }

    public DatasetFile fileName(String fileName) {
        this.setFileName(fileName);
        return this;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStoragePath() {
        return this.storagePath;
    }

    public DatasetFile storagePath(String storagePath) {
        this.setStoragePath(storagePath);
        return this;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getContentType() {
        return this.contentType;
    }

    public DatasetFile contentType(String contentType) {
        this.setContentType(contentType);
        return this;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public DatasetType getDatasetType() {
        return this.datasetType;
    }

    public DatasetFile datasetType(DatasetType datasetType) {
        this.setDatasetType(datasetType);
        return this;
    }

    public void setDatasetType(DatasetType datasetType) {
        this.datasetType = datasetType;
    }

    public ImportStatus getStatus() {
        return this.status;
    }

    public DatasetFile status(ImportStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(ImportStatus status) {
        this.status = status;
    }

    public Long getRowCount() {
        return this.rowCount;
    }

    public DatasetFile rowCount(Long rowCount) {
        this.setRowCount(rowCount);
        return this;
    }

    public void setRowCount(Long rowCount) {
        this.rowCount = rowCount;
    }

    public Instant getUploadedAt() {
        return this.uploadedAt;
    }

    public DatasetFile uploadedAt(Instant uploadedAt) {
        this.setUploadedAt(uploadedAt);
        return this;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public Instant getImportedAt() {
        return this.importedAt;
    }

    public DatasetFile importedAt(Instant importedAt) {
        this.setImportedAt(importedAt);
        return this;
    }

    public void setImportedAt(Instant importedAt) {
        this.importedAt = importedAt;
    }

    public String getErrorSummary() {
        return this.errorSummary;
    }

    public DatasetFile errorSummary(String errorSummary) {
        this.setErrorSummary(errorSummary);
        return this;
    }

    public void setErrorSummary(String errorSummary) {
        this.errorSummary = errorSummary;
    }

    public Farm getFarm() {
        return this.farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public DatasetFile farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public User getUploadedBy() {
        return this.uploadedBy;
    }

    public void setUploadedBy(User user) {
        this.uploadedBy = user;
    }

    public DatasetFile uploadedBy(User user) {
        this.setUploadedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DatasetFile)) {
            return false;
        }
        return getId() != null && getId().equals(((DatasetFile) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DatasetFile{" +
            "id=" + getId() +
            ", fileName='" + getFileName() + "'" +
            ", storagePath='" + getStoragePath() + "'" +
            ", contentType='" + getContentType() + "'" +
            ", datasetType='" + getDatasetType() + "'" +
            ", status='" + getStatus() + "'" +
            ", rowCount=" + getRowCount() +
            ", uploadedAt='" + getUploadedAt() + "'" +
            ", importedAt='" + getImportedAt() + "'" +
            ", errorSummary='" + getErrorSummary() + "'" +
            "}";
    }
}
