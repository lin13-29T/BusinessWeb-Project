package com.businessweb.backend.service;

import com.businessweb.backend.dto.PromocionRequest;
import com.businessweb.backend.dto.PromocionResponse;
import com.businessweb.backend.repository.PromocionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromocionService {

    private final PromocionRepository repo;

    @Autowired
    public PromocionService(PromocionRepository repo) {
        this.repo = repo;
    }

    public List<PromocionResponse> porNegocio(String idnegocio) {
        return repo.porNegocio(idnegocio);
    }

    public List<PromocionResponse> listarTodas() {
        return repo.listarTodas();
    }

    public List<PromocionResponse> buscar(String texto) {
        return repo.buscar(texto);
    }

    public List<PromocionResponse> listarVigentes() {
    return repo.listarVigentes();
}
    
    public void crear(PromocionRequest req) {
        repo.crear(req);
    }

    public void modificar(String idpromocion, PromocionRequest req) {
        repo.modificar(idpromocion, req);
    }

    public void eliminar(String idpromocion) {
        repo.eliminar(idpromocion);
    }
}