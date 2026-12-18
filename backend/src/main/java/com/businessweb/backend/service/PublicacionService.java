package com.businessweb.backend.service;

import com.businessweb.backend.dto.PublicacionRequest;
import com.businessweb.backend.dto.PublicacionResponse;
import com.businessweb.backend.repository.PublicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicacionService {

    private final PublicacionRepository repo;

    @Autowired
    public PublicacionService(PublicacionRepository repo) {
        this.repo = repo;
    }

    // ========== LECTURA ==========
    public List<PublicacionResponse> porNegocio(String idnegocio) {
        return repo.porNegocio(idnegocio);
    }

    public List<PublicacionResponse> recientes(int limite) {
        return repo.recientes(limite);
    }

    public List<PublicacionResponse> buscar(String texto) {
        return repo.buscar(texto);
    }

    public Integer darLike(String idpublicacion) {
        repo.darLike(idpublicacion);
        return repo.obtenerLikes(idpublicacion);
    }

    // ========== CREAR ==========
    public void crear(PublicacionRequest req) {
        repo.crear(req);
    }

    // ========== MODIFICAR ==========
    public void modificar(String idpublicacion, PublicacionRequest req) {
        repo.modificar(idpublicacion, req);
    }

    // ========== ELIMINAR ==========
    public void eliminar(String idpublicacion) {
        repo.eliminar(idpublicacion);
    }
}