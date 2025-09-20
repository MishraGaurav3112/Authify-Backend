package com.SpringSecurity.Authifyy.io;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Primary;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "New Password is required")
    private String newPassword;

    @NotBlank(message = "OTP is required")
    private String otp;

    @NotBlank(message = "Email is Required")
    private String email;
}
