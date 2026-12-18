package com.businessweb.backend.service;

import com.businessweb.backend.dto.ProductoRequest;
import com.businessweb.backend.dto.ProductoResponse;
import com.businessweb.backend.error.BusinessException;
import com.businessweb.backend.error.DbErrorHelper;
import com.businessweb.backend.error.ErrorCodes;
import com.businessweb.backend.repository.NegocioRepository;
import com.businessweb.backend.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    private final ProductoRepository repo;
    private final NegocioRepository negocioRepo;  // ← NUEVO

    @Autowired
    public ProductoService(ProductoRepository repo, NegocioRepository negocioRepo) {
        this.repo = repo;
        this.negocioRepo = negocioRepo;
    }

    // ========== LECTURA ==========
    public List<ProductoResponse> porNegocio(String idnegocio) {
        return repo.porNegocio(idnegocio);
    }

    public ProductoResponse buscarPorId(String idproducto) {
        return repo.buscarPorId(idproducto);
    }

    // ========== CREAR ==========
    public void crear(ProductoRequest req) {
        // El negocio debe existir
        if (req.getIdnegocio() == null || negocioRepo.buscarPorId(req.getIdnegocio()) == null) {
            throw new BusinessException(
                ErrorCodes.NEGOCIO_NOT_FOUND,
                "El negocio al que intentas añadir el producto no existe.",
                HttpStatus.NOT_FOUND);
        }
        try {
            repo.crear(req);
        } catch (Exception ex) {
            throw traducir(ex, "crear producto");
        }
    }

    // ========== MODIFICAR ==========
    public void modificar(String idproducto, ProductoRequest req) {
        if (repo.buscarPorId(idproducto) == null) {
            throw new BusinessException(
                ErrorCodes.PRODUCTO_NOT_FOUND,
                "El producto que intentas actualizar no existe.",
                HttpStatus.NOT_FOUND);
        }
        try {
            repo.modificar(idproducto, req);
        } catch (Exception ex) {
            throw traducir(ex, "modificar producto " + idproducto);
        }
    }

    // ========== ELIMINAR ==========
    public void eliminar(String idproducto) {
        if (repo.buscarPorId(idproducto) == null) {
            throw new BusinessException(
                ErrorCodes.PRODUCTO_NOT_FOUND,
                "El producto que intentas eliminar ya no existe.",
                HttpStatus.NOT_FOUND);
        }
        try {
            repo.eliminar(idproducto);
        } catch (Exception ex) {
            throw traducir(ex, "eliminar producto " + idproducto);
        }
    }

    // ========== HELPER ==========
    private BusinessException traducir(Exception ex, String contexto) {
        String msg = DbErrorHelper.mensajeCompleto(ex);

        if (DbErrorHelper.esDuplicado(msg)) {
            return new BusinessException(
                ErrorCodes.PRODUCTO_DUPLICADO,
                "Ya existe un producto con ese nombre en este negocio.",
                HttpStatus.CONFLICT);
        }
        if (DbErrorHelper.esForeignKey(msg)) {
            return new BusinessException(
                ErrorCodes.DATOS_RELACIONADOS,
                "No se puede completar la operación: el negocio asociado no existe.",
                HttpStatus.CONFLICT);
        }
        if (DbErrorHelper.esNotNull(msg)) {
            return new BusinessException(
                ErrorCodes.DATOS_INCOMPLETOS,
                "Faltan datos obligatorios del producto.",
                HttpStatus.BAD_REQUEST);
        }
        log.error("Error no controlado al {}: {}", contexto, ex.getMessage(), ex);
        return new BusinessException(
            ErrorCodes.OPERACION_FALLIDA,
            "No se pudo completar la operación. Inténtalo de nuevo más tarde.",
            HttpStatus.INTERNAL_SERVER_ERROR);
    }
}