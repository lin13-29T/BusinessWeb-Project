package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicacionResponse {
    private String idpublicacion;
    private String idnegocio;
    private String nombreNegocio;    
    private String contenido;
    private String descripcion;
    private String fechapublicacion;
    private Integer likes;
}