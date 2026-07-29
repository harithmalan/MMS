package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.DatasetType;
import com.mycotech.backend.domain.enumeration.ImportStatus;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.DatasetFile} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DatasetFileDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String fileName;

    @NotNull
    @Size(max = 500)
    private String storagePath;

    @Size(max = 120)
    private String contentType;

    @NotNull
    private DatasetType datasetType;

    @NotNull
    private ImportStatus status;

    @Min(value = 0L)
    private Long rowCount;

    @NotNull
    private Instant uploadedAt;

    private Instant importedAt;

    @Lob
    private String errorSummary;

    @NotNull
    private FarmDTO farm;

    private UserDTO uploadedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public DatasetType getDatasetType() {
        return datasetType;
    }

    public void setDatasetType(DatasetType datasetType) {
        this.datasetType = datasetType;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public void setStatus(ImportStatus status) {
        this.status = status;
    }

    public Long getRowCount() {
        return rowCount;
    }

    public void setRowCount(Long rowCount) {
        this.rowCount = rowCount;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Instant uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public Instant getImportedAt() {
        return importedAt;
    }

    public void setImportedAt(Instant importedAt) {
        this.importedAt = importedAt;
    }

    public String getErrorSummary() {
        return errorSummary;
    }

    public void setErrorSummary(String errorSummary) {
        this.errorSummary = errorSummary;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public UserDTO getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserDTO uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DatasetFileDTO)) {
            return false;
        }

        DatasetFileDTO datasetFileDTO = (DatasetFileDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, datasetFileDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DatasetFileDTO{" +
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
            ", farm=" + getFarm() +
            ", uploadedBy=" + getUploadedBy() +
            "}";
    }
}
