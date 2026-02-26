package com.mikheil.lore.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserUpdateDto {
    @JsonProperty("user_name")
    private String name; // no @NotBlank -> can be null

    @Email
    @JsonProperty("user_email")
    private String email; // optional; still validate format when present

    @Size(min = 8)
    @JsonProperty("user_password")
    private String password;
}
