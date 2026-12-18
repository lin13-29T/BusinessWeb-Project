package com.businessweb.backend.service;

import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.dto.PublicacionResponse;
import com.businessweb.backend.dto.ResennaResponse;
import com.businessweb.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    @Autowired
    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public List<ResennaResponse> resennasDeUsuario(String nombreusuario) {
        return repo.resennasDeUsuario(nombreusuario);
    }

    public List<NegocioResponse> negociosDeUsuario(String nombreusuario) {
        return repo.negociosDeUsuario(nombreusuario);
    }

    public List<PublicacionResponse> publicacionesDeUsuario(String nombreusuario) {
        return repo.publicacionesDeUsuario(nombreusuario);
    }
}