package com.businessweb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ServicioNegocioRequest {

    @NotBlank(message = "Debes elegir un servicio")
    private String idservicio;

    @NotBlank(message = "Falta el negocio al que se asigna el servicio")
    private String idnegocio;
}