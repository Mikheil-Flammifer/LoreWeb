package com.mikheil.lore.dto.profile;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mikheil.lore.entity.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDto {

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("user_email")
    private String userEmail;

    @JsonProperty("role")
    private UserRole userRole;

    @JsonProperty("is_account_verified")
    private Boolean isAccountVerified;

    @JsonProperty("created_at")
    private Instant createdAt;
}
