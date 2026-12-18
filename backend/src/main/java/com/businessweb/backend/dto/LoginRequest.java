package com.businessweb.backend.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String nombreusuario;
    private String contrasenna;
}