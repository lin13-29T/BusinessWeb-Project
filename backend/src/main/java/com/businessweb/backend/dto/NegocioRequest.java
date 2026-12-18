package com.businessweb.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NegocioRequest {

    private String idnegocio;   // no se valida: lo asigna el backend

    @NotBlank(message = "El nombre del negocio es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar 120 caracteres")
    private String nombre;

    @Size(max = 2000, message = "La descripción no puede superar 2000 caracteres")
    private String descripcion;

    private String logo;

    @NotBlank(message = "Debes elegir un tipo de negocio")
    private String tipo;

    @NotBlank(message = "Falta el administrador del negocio")
    private String cuentaadmin;

    @NotBlank(message = "La ubicación es obligatoria")
    @Size(max = 255, message = "La ubicación no puede superar 255 caracteres")
    private String ubicacion;
}