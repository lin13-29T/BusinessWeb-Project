package com.businessweb.backend.dto;

import lombok.Data;

@Data
public class RegistroRequest {
    private String nombreusuario;
    private String contrasenna;
    private String correo;
    private String tipousuario;
}