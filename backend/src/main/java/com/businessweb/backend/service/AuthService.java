package com.businessweb.backend.service;

import com.businessweb.backend.dto.LoginResponse;
import com.businessweb.backend.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.businessweb.backend.dto.RegistroResponse;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthRepository authRepository;

    @Autowired
    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public LoginResponse login(String nombreusuario, String contrasenna) {
        return authRepository.login(nombreusuario, contrasenna);
    }
    
    public RegistroResponse registro(String nombreusuario, String contrasenna,
                                 String correo, String tipousuario) {
    try {
        authRepository.crearCuenta(nombreusuario, contrasenna, correo, tipousuario);
        return new RegistroResponse(true, "Cuenta creada exitosamente");
    } catch (Exception e) {
        String mensaje = e.getMessage();
        // La función SQL lanza: "El usuario X ya existe"
        if (mensaje != null && mensaje.contains("ya existe")) {
            return new RegistroResponse(false, "Ese usuario ya existe");
        }
        return new RegistroResponse(false, "Error al crear la cuenta: " + mensaje);
    }
}
}