package com.order.app.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
	  @NotBlank(message = "Email is required")
	    @Email(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
	    message = "Please enter a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
