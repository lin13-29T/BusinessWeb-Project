package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromocionResponse {
    private String idpromocion;
    private String idnegocio;
    private String nombreNegocio; 
    private String descripcion;
    private String fechainicio;
    private String fechafin;
}