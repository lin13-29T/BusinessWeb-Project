package com.businessweb.backend.dto;

import lombok.Data;

@Data
public class ResennaRequest {
    private String idnegocio;
    private String idusuario;
    private String opinion;
    private Integer cantidadestrellas;
}