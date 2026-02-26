package com.mikheil.lore.dto.profile;

import com.mikheil.lore.entity.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProfileRequestDto {
    private String token;

    private String userName;

    @Email(message = "Must be a valid email address")
    private String userEmail;

    @Size(min = 8, message = "Password have to contain at list 8 characters")
    private String userPassword;


    private String userRepeatPassword;

    private UserRole userRole = UserRole.USER;

    private String message;

    private UserRole roles;
}
