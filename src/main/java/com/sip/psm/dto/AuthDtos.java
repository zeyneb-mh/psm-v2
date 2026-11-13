package com.sip.psm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, message = "6 caracteres minimum") String password,
            String nom,
            String prenom,
            String tel) {}

    public record AuthResponse(
            String token,
            String type,
            Long id,
            String email,
            String nom,
            String prenom,
            List<String> roles) {}

    public record MessageResponse(String message) {}
}
