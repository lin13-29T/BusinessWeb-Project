package com.businessweb.backend.error;

public final class ErrorCodes {

    // Usuarios
    public static final String USER_NOT_FOUND         = "USER_NOT_FOUND";

    // Negocios
    public static final String NEGOCIO_NOT_FOUND      = "NEGOCIO_NOT_FOUND";
    public static final String NEGOCIO_DUPLICADO      = "NEGOCIO_DUPLICADO";

    // Productos
    public static final String PRODUCTO_NOT_FOUND     = "PRODUCTO_NOT_FOUND";
    public static final String PRODUCTO_DUPLICADO     = "PRODUCTO_DUPLICADO";

    // Servicios
    public static final String SERVICIO_NOT_FOUND     = "SERVICIO_NOT_FOUND";
    public static final String SERVICIO_YA_ASIGNADO   = "SERVICIO_YA_ASIGNADO";

    // Genéricos de BD
    public static final String DATOS_RELACIONADOS     = "DATOS_RELACIONADOS";
    public static final String DATOS_INCOMPLETOS      = "DATOS_INCOMPLETOS";
    public static final String OPERACION_FALLIDA      = "OPERACION_FALLIDA";

    private ErrorCodes() {}
}