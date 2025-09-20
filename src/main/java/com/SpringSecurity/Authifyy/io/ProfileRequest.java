package com.SpringSecurity.Authifyy.io;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor

public class ProfileRequest {

    @NotBlank(message = "Name Should be not empty")
    private String name;

    @Email(message = "Enter valid email Address ")
    @NotNull( message = "Email should be not empty")
    private String email;
    @Size(min = 6, message = "Password must be atleast 6 character")
    private String password;
}
