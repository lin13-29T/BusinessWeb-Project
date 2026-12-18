package com.businessweb.backend.controller;

import com.businessweb.backend.dto.LoginRequest;
import com.businessweb.backend.dto.LoginResponse;
import com.businessweb.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.businessweb.backend.dto.RegistroRequest;
import com.businessweb.backend.dto.RegistroResponse;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(
            request.getNombreusuario(),
            request.getContrasenna()
        );
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/registro")
    public ResponseEntity<RegistroResponse> registro(@RequestBody RegistroRequest request) {
       RegistroResponse response = authService.registro(
          request.getNombreusuario(),
          request.getContrasenna(),
          request.getCorreo(),
          request.getTipousuario()
        );
      return ResponseEntity.ok(response);
    }

}