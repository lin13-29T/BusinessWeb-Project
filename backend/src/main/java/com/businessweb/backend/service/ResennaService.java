package com.businessweb.backend.service;


import com.businessweb.backend.dto.ResennaResponse;
import com.businessweb.backend.repository.ResennaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.businessweb.backend.dto.ResennaRequest;

import java.util.List;

@Service
public class ResennaService {

    private final ResennaRepository repo;

    @Autowired
    public ResennaService(ResennaRepository repo) {
        this.repo = repo;
    }

    public List<ResennaResponse> porNegocio(String idnegocio) {
        return repo.porNegocio(idnegocio);
    }
    
    public void crear(ResennaRequest req) {
    repo.crear(req.getIdnegocio(), req.getIdusuario(),
               req.getOpinion(), req.getCantidadestrellas());
}

   public void modificar(String idresenna, ResennaRequest req) {
     repo.modificar(idresenna, req.getOpinion(), req.getCantidadestrellas());
  }

  public void eliminar(String idresenna) {
      repo.eliminar(idresenna);
   }
}