package com.mycotech.backend.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mycotech.backend.domain.enumeration.LogCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * A CultivationLog.
 */
@Entity
@Table(name = "cultivation_log")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CultivationLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "logged_at", nullable = false)
    private Instant loggedAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private LogCategory category;

    @NotNull
    @Size(max = 160)
    @Column(name = "title", length = 160, nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Size(max = 120)
    @Column(name = "temperature_note", length = 120)
    private String temperatureNote;

    @Size(max = 120)
    @Column(name = "humidity_note", length = 120)
    private String humidityNote;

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
    @JsonIgnoreProperties(value = { "farm" }, allowSetters = true)
    private GrowingRoom room;

    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public CultivationLog id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getLoggedAt() {
        return this.loggedAt;
    }

    public CultivationLog loggedAt(Instant loggedAt) {
        this.setLoggedAt(loggedAt);
        return this;
    }

    public void setLoggedAt(Instant loggedAt) {
        this.loggedAt = loggedAt;
    }

    public LogCategory getCategory() {
        return this.category;
    }

    public CultivationLog category(LogCategory category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(LogCategory category) {
        this.category = category;
    }

    public String getTitle() {
        return this.title;
    }

    public CultivationLog title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public CultivationLog description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTemperatureNote() {
        return this.temperatureNote;
    }

    public CultivationLog temperatureNote(String temperatureNote) {
        this.setTemperatureNote(temperatureNote);
        return this;
    }

    public void setTemperatureNote(String temperatureNote) {
        this.temperatureNote = temperatureNote;
    }

    public String getHumidityNote() {
        return this.humidityNote;
    }

    public CultivationLog humidityNote(String humidityNote) {
        this.setHumidityNote(humidityNote);
        return this;
    }

    public void setHumidityNote(String humidityNote) {
        this.humidityNote = humidityNote;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public CultivationLog imageUrl(String imageUrl) {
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

    public CultivationLog farm(Farm farm) {
        this.setFarm(farm);
        return this;
    }

    public CultivationBatch getBatch() {
        return this.batch;
    }

    public void setBatch(CultivationBatch cultivationBatch) {
        this.batch = cultivationBatch;
    }

    public CultivationLog batch(CultivationBatch cultivationBatch) {
        this.setBatch(cultivationBatch);
        return this;
    }

    public GrowingRoom getRoom() {
        return this.room;
    }

    public void setRoom(GrowingRoom growingRoom) {
        this.room = growingRoom;
    }

    public CultivationLog room(GrowingRoom growingRoom) {
        this.setRoom(growingRoom);
        return this;
    }

    public User getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public CultivationLog createdBy(User user) {
        this.setCreatedBy(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CultivationLog)) {
            return false;
        }
        return getId() != null && getId().equals(((CultivationLog) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CultivationLog{" +
            "id=" + getId() +
            ", loggedAt='" + getLoggedAt() + "'" +
            ", category='" + getCategory() + "'" +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", temperatureNote='" + getTemperatureNote() + "'" +
            ", humidityNote='" + getHumidityNote() + "'" +
            ", imageUrl='" + getImageUrl() + "'" +
            "}";
    }
}
