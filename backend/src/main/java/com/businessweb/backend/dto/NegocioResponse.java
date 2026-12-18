package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NegocioResponse {
    private String idnegocio;
    private String nombre;
    private String descripcion;
    private String logo;
    private String tipo;
    private String tipoNombre;
    private String cuentaadmin;
    private String ubicacion;
}