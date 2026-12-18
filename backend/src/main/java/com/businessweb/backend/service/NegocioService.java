package com.businessweb.backend.service;

import com.businessweb.backend.dto.NegocioRequest;
import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.error.BusinessException;
import com.businessweb.backend.error.DbErrorHelper;
import com.businessweb.backend.error.ErrorCodes;
import com.businessweb.backend.repository.NegocioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NegocioService {

    private static final Logger log = LoggerFactory.getLogger(NegocioService.class);

    private final NegocioRepository negocioRepository;

    @Autowired
    public NegocioService(NegocioRepository negocioRepository) {
        this.negocioRepository = negocioRepository;
    }

    // ========== LECTURA (sin cambios) ==========
    public List<NegocioResponse> listarTodos() { return negocioRepository.listarTodos(); }
    public NegocioResponse buscarPorId(String id) { return negocioRepository.buscarPorId(id); }
    public List<NegocioResponse> listarPorTipo(String tipo) { return negocioRepository.listarPorTipo(tipo); }
    public List<NegocioResponse> buscarPorNombre(String texto) { return negocioRepository.buscarPorNombre(texto); }
    public List<NegocioResponse> buscarGlobal(String texto) { return negocioRepository.buscarGlobal(texto); }
    public List<NegocioResponse> porTipo(String tipo) { return negocioRepository.porTipo(tipo); }
    public List<NegocioResponse> porUbicacion(String ubicacion) { return negocioRepository.porUbicacion(ubicacion); }
    public List<NegocioResponse> porUbicacionTipo(String u, String t) { return negocioRepository.porUbicacionTipo(u, t); }
    public List<Map<String, Object>> masValorados(int l) { return negocioRepository.masValorados(l); }
    public List<Map<String, Object>> conResennas() { return negocioRepository.conResennas(); }
    public List<NegocioResponse> porServicio(String idservicio) { return negocioRepository.porServicio(idservicio); }
    public List<Map<String, Object>> resennasPorNegocio(String idnegocio) { return negocioRepository.resennasPorNegocio(idnegocio); }
    public List<Map<String, Object>> promocionesEntreFechas(String i, String f) { return negocioRepository.promocionesEntreFechas(i, f); }

    // ========== CREAR ==========
    public void crear(NegocioRequest req) {
        try {
            negocioRepository.crear(
                req.getNombre(),
                req.getDescripcion(),
                req.getLogo(),
                req.getTipo(),
                req.getUbicacion(),
                req.getCuentaadmin()
            );
        } catch (Exception ex) {
            throw traducir(ex, "crear negocio");
        }
    }

    // ========== MODIFICAR ==========
    public void modificar(String idnegocio, NegocioRequest req) {
        // Verificación previa: el negocio existe
        if (negocioRepository.buscarPorId(idnegocio) == null) {
            throw new BusinessException(
                ErrorCodes.NEGOCIO_NOT_FOUND,
                "El negocio que intentas actualizar no existe.",
                HttpStatus.NOT_FOUND);
        }
        try {
            negocioRepository.modificar(idnegocio, req);
        } catch (Exception ex) {
            throw traducir(ex, "modificar negocio " + idnegocio);
        }
    }

    // ========== ELIMINAR ==========
    public void eliminar(String idnegocio) {
        if (negocioRepository.buscarPorId(idnegocio) == null) {
            throw new BusinessException(
                ErrorCodes.NEGOCIO_NOT_FOUND,
                "El negocio que intentas eliminar ya no existe.",
                HttpStatus.NOT_FOUND);
        }
        try {
            negocioRepository.eliminar(idnegocio);
        } catch (Exception ex) {
            throw traducir(ex, "eliminar negocio " + idnegocio);
        }
    }

    // ========== HELPER ==========
    private BusinessException traducir(Exception ex, String contexto) {
        String msg = DbErrorHelper.mensajeCompleto(ex);

        if (DbErrorHelper.esDuplicado(msg)) {
            return new BusinessException(
                ErrorCodes.NEGOCIO_DUPLICADO,
                "Ya existe un negocio con ese nombre.",
                HttpStatus.CONFLICT);
        }
        if (DbErrorHelper.esForeignKey(msg)) {
            return new BusinessException(
                ErrorCodes.DATOS_RELACIONADOS,
                "No se puede completar la operación: falta información relacionada (tipo de negocio o administrador).",
                HttpStatus.CONFLICT);
        }
        if (DbErrorHelper.esNotNull(msg)) {
            return new BusinessException(
                ErrorCodes.DATOS_INCOMPLETOS,
                "Faltan datos obligatorios para completar la operación.",
                HttpStatus.BAD_REQUEST);
        }
        // No reconocido → loguea y deja subir a handleGeneric (500 + mensaje genérico)
        log.error("Error no controlado al {}: {}", contexto, ex.getMessage(), ex);
        return new BusinessException(
            ErrorCodes.OPERACION_FALLIDA,
            "No se pudo completar la operación. Inténtalo de nuevo más tarde.",
            HttpStatus.INTERNAL_SERVER_ERROR);
    }
}