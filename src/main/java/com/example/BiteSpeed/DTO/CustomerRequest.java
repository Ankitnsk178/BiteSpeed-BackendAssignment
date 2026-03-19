package com.example.BiteSpeed.DTO;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class CustomerRequest {
    @Email(message = "Invalid Email Format")
    private String email;
    private String phoneNumber;
}
