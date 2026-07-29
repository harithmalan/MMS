package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.MemberRole;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.FarmMember} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class FarmMemberDTO implements Serializable {

    private Long id;

    @NotNull
    private MemberRole role;

    @NotNull
    private Boolean active;

    private Instant invitedAt;

    private Instant joinedAt;

    @NotNull
    private FarmDTO farm;

    @NotNull
    private UserDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Instant getInvitedAt() {
        return invitedAt;
    }

    public void setInvitedAt(Instant invitedAt) {
        this.invitedAt = invitedAt;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FarmMemberDTO)) {
            return false;
        }

        FarmMemberDTO farmMemberDTO = (FarmMemberDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, farmMemberDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "FarmMemberDTO{" +
            "id=" + getId() +
            ", role='" + getRole() + "'" +
            ", active='" + getActive() + "'" +
            ", invitedAt='" + getInvitedAt() + "'" +
            ", joinedAt='" + getJoinedAt() + "'" +
            ", farm=" + getFarm() +
            ", user=" + getUser() +
            "}";
    }
}
