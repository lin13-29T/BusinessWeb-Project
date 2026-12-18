package com.businessweb.backend.repository;

import com.businessweb.backend.dto.ServicioResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class ServicioRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ServicioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Mapper: convierte cada fila SQL en un ServicioResponse
    private final RowMapper<ServicioResponse> mapper = (ResultSet rs, int rowNum) -> {
        ServicioResponse s = new ServicioResponse();
        s.setIdservicio(rs.getString("id"));
        s.setNombre(rs.getString("nombre"));
        s.setDescripcion(rs.getString("descripcion"));
        return s;
    };

    // ========== LISTAR TODOS LOS SERVICIOS DEL SISTEMA ==========
    public List<ServicioResponse> listarTodos() {
        String sql = "SELECT id, nombre, descripcion FROM servicio ORDER BY nombre";
        return jdbcTemplate.query(sql, mapper);
    }

    // ========== LISTAR SERVICIOS DE UN NEGOCIO ==========
    public List<ServicioResponse> porNegocio(String idnegocio) {
        String sql = "SELECT s.id, s.nombre, s.descripcion " +
                     "FROM servicio s " +
                     "INNER JOIN servicionegocio sn ON sn.idservicio = s.id " +
                     "WHERE sn.idnegocio = ? " +
                     "ORDER BY s.nombre";
        return jdbcTemplate.query(sql, mapper, idnegocio);
    }

    // ========== ASIGNAR SERVICIO A NEGOCIO ==========
    public void agregar(String idservicio, String idnegocio) {
        String sql = "SELECT agregar_servicio(?, ?)";
        jdbcTemplate.queryForObject(sql, Object.class, idservicio, idnegocio);
    }

    // ========== QUITAR SERVICIO DE NEGOCIO ==========
    public void quitar(String idservicio, String idnegocio) {
        String sql = "SELECT quitar_servicio(?, ?)";
        jdbcTemplate.queryForObject(sql, Object.class, idservicio, idnegocio);
    }
}