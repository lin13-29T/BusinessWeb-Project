package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestacadaResponse {
    private String idpublicacion;
    private String idnegocio;
    private String nombreNegocio;
    private String descripcion;
    private String contenido;
    private String fechapublicacion;
    private Integer cantidadlikes;
}