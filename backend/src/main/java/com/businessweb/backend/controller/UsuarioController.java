package com.businessweb.backend.controller;

import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.dto.PublicacionResponse;
import com.businessweb.backend.dto.ResennaResponse;
import com.businessweb.backend.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private final UsuarioService service;

    @Autowired
    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/{nombreusuario}/resennas")
    public ResponseEntity<List<ResennaResponse>> resennas(@PathVariable String nombreusuario) {
        return ResponseEntity.ok(service.resennasDeUsuario(nombreusuario));
    }

    @GetMapping("/{nombreusuario}/negocios")
    public ResponseEntity<List<NegocioResponse>> negocios(@PathVariable String nombreusuario) {
        return ResponseEntity.ok(service.negociosDeUsuario(nombreusuario));
    }

    @GetMapping("/{nombreusuario}/publicaciones")
    public ResponseEntity<List<PublicacionResponse>> publicaciones(@PathVariable String nombreusuario) {
        return ResponseEntity.ok(service.publicacionesDeUsuario(nombreusuario));
    }
}