package com.businessweb.backend.dto;

import lombok.Data;

@Data
public class PromocionRequest {
    private String idpromocion;
    private String idnegocio;
    private String descripcion;
    private String fechainicio;
    private String fechafin;
}