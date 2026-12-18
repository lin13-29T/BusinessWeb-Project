package com.businessweb.backend.dto;

import lombok.Data;

@Data
public class PublicacionRequest {
    private String idpublicacion;
    private String idnegocio;
    private String contenido;
    private String descripcion;
    private String fechapublicacion;
}