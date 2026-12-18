package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResennaResponse {
    private String id;
    private String idnegocio;
    private String nombreNegocio;    
    private String idusuario;
    private String opinion;
    private Integer cantidadestrellas;
}