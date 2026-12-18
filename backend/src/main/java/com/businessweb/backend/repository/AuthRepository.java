package com.businessweb.backend.repository;

import com.businessweb.backend.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;

@Repository
public class AuthRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AuthRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LoginResponse login(String nombreusuario, String contrasenna) {
        return jdbcTemplate.execute((Connection conn) -> {
            // Como login() devuelve SETOF record, hay que especificar las columnas con AS
            String sql = "SELECT * FROM login(?, ?) " +
                         "AS (exito BOOLEAN, nombreusuario VARCHAR, correo VARCHAR, " +
                         "tipousuario VARCHAR, mensaje VARCHAR)";

            try (CallableStatement cs = conn.prepareCall(sql)) {
                cs.setString(1, nombreusuario);
                cs.setString(2, contrasenna);

                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        return new LoginResponse(
                            rs.getBoolean("exito"),
                            rs.getString("nombreusuario"),
                            rs.getString("correo"),
                            rs.getString("tipousuario"),
                            rs.getString("mensaje")
                        );
                    }
                }
            }
            return new LoginResponse(false, null, null, null, "Sin respuesta del servidor");
        });
    }
    
    public void crearCuenta(String nombreusuario, String contrasenna,
                        String correo, String tipousuario) {
    // La función crear_cuenta() no devuelve nada, solo lanza excepción si el usuario existe
    String sql = "SELECT crear_cuenta(?, ?, ?, ?)";
    jdbcTemplate.queryForObject(sql, Object.class,
        nombreusuario, contrasenna, correo, tipousuario);
   }
}