package com.businessweb.backend.service;

import com.businessweb.backend.dto.ServicioResponse;
import com.businessweb.backend.error.BusinessException;
import com.businessweb.backend.error.DbErrorHelper;
import com.businessweb.backend.error.ErrorCodes;
import com.businessweb.backend.repository.NegocioRepository;
import com.businessweb.backend.repository.ServicioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioService {

    private static final Logger log = LoggerFactory.getLogger(ServicioService.class);

    private final ServicioRepository repo;
    private final NegocioRepository negocioRepo;  // ← NUEVO

    @Autowired
    public ServicioService(ServicioRepository repo, NegocioRepository negocioRepo) {
        this.repo = repo;
        this.negocioRepo = negocioRepo;
    }

    // ========== LECTURA ==========
    public List<ServicioResponse> listarTodos() {
        return repo.listarTodos();
    }

    public List<ServicioResponse> porNegocio(String idnegocio) {
        return repo.porNegocio(idnegocio);
    }

    // ========== AGREGAR ==========
    public void agregar(String idservicio, String idnegocio) {
        // 1) El negocio debe existir
        if (idnegocio == null || negocioRepo.buscarPorId(idnegocio) == null) {
            throw new BusinessException(
                ErrorCodes.NEGOCIO_NOT_FOUND,
                "El negocio al que intentas asignar el servicio no existe.",
                HttpStatus.NOT_FOUND);
        }

        // 2) El servicio debe existir en el catálogo
        boolean servicioExiste = repo.listarTodos().stream()
                .anyMatch(s -> s.getIdservicio().equals(idservicio));
        if (!servicioExiste) {
            throw new BusinessException(
                ErrorCodes.SERVICIO_NOT_FOUND,
                "El servicio seleccionado no existe.",
                HttpStatus.NOT_FOUND);
        }

        // 3) No debe estar ya asignado
        boolean yaAsignado = repo.porNegocio(idnegocio).stream()
                .anyMatch(s -> s.getIdservicio().equals(idservicio));
        if (yaAsignado) {
            throw new BusinessException(
                ErrorCodes.SERVICIO_YA_ASIGNADO,
                "Ese servicio ya está asignado a este negocio.",
                HttpStatus.CONFLICT);
        }

        // 4) Insertar
        try {
            repo.agregar(idservicio, idnegocio);
        } catch (Exception ex) {
            throw traducir(ex, "agregar servicio " + idservicio + " a negocio " + idnegocio);
        }
    }

    // ========== QUITAR ==========
    public void quitar(String idservicio, String idnegocio) {
        try {
            repo.quitar(idservicio, idnegocio);
        } catch (Exception ex) {
            throw traducir(ex, "quitar servicio " + idservicio + " de negocio " + idnegocio);
        }
    }

    // ========== HELPER ==========
    private BusinessException traducir(Exception ex, String contexto) {
        String msg = DbErrorHelper.mensajeCompleto(ex);

        if (DbErrorHelper.esDuplicado(msg)) {
            return new BusinessException(
                ErrorCodes.SERVICIO_YA_ASIGNADO,
                "Ese servicio ya está asignado a este negocio.",
                HttpStatus.CONFLICT);
        }
        if (DbErrorHelper.esForeignKey(msg)) {
            return new BusinessException(
                ErrorCodes.DATOS_RELACIONADOS,
                "No se puede completar la operación: falta información relacionada.",
                HttpStatus.CONFLICT);
        }
        log.error("Error no controlado al {}: {}", contexto, ex.getMessage(), ex);
        return new BusinessException(
            ErrorCodes.OPERACION_FALLIDA,
            "No se pudo completar la operación. Inténtalo de nuevo más tarde.",
            HttpStatus.INTERNAL_SERVER_ERROR);
    }
}