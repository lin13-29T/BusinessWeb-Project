package com.businessweb.backend.repository;

import com.businessweb.backend.dto.PublicacionRequest;
import com.businessweb.backend.dto.PublicacionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;

@Repository
public class PublicacionRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PublicacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PublicacionResponse> mapper = (ResultSet rs, int rowNum) -> {
        PublicacionResponse p = new PublicacionResponse();
        p.setIdpublicacion(rs.getString("idpublicacion"));
        p.setIdnegocio(rs.getString("idnegocio"));
        p.setNombreNegocio(rs.getString("nombre_negocio"));
        p.setContenido(rs.getString("contenido"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setFechapublicacion(rs.getString("fechapublicacion"));
        p.setLikes(rs.getInt("likes"));
        return p;
    };

    // ========== LECTURA ==========
    public List<PublicacionResponse> porNegocio(String idnegocio) {
        String sql = "SELECT p.idpublicacion, p.idnegocio, p.contenido, p.descripcion, " +
                     "       p.fechapublicacion, p.likes, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM publicacion p " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "WHERE p.idnegocio = ? " +
                     "ORDER BY p.fechapublicacion DESC, p.idpublicacion DESC";
        return jdbcTemplate.query(sql, mapper, idnegocio);
    }

    public List<PublicacionResponse> recientes(int limite) {
        String sql = "SELECT p.idpublicacion, p.idnegocio, p.contenido, p.descripcion, " +
                     "       p.fechapublicacion, p.likes, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM publicacion p " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "ORDER BY p.fechapublicacion DESC, p.idpublicacion DESC " +
                     "LIMIT ?";
        return jdbcTemplate.query(sql, mapper, limite);
    }

    public List<PublicacionResponse> buscar(String texto) {
        String sql = "SELECT p.idpublicacion, p.idnegocio, p.contenido, p.descripcion, " +
                     "       p.fechapublicacion, p.likes, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM publicacion p " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "WHERE LOWER(p.descripcion) LIKE LOWER(?) " +
                     "   OR LOWER(p.contenido) LIKE LOWER(?) " +
                     "ORDER BY p.fechapublicacion DESC " +
                     "LIMIT 10";
        String patron = "%" + texto + "%";
        return jdbcTemplate.query(sql, mapper, patron, patron);
    }

    public void darLike(String idpublicacion) {
        String sql = "SELECT dar_like(?)";
        jdbcTemplate.queryForObject(sql, Object.class, idpublicacion);
    }

    public Integer obtenerLikes(String idpublicacion) {
        String sql = "SELECT likes FROM publicacion WHERE idpublicacion = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, idpublicacion);
    }

    // ========== CREAR ==========
    public void crear(PublicacionRequest req) {
        String fecha = req.getFechapublicacion();
        if (fecha == null || fecha.isEmpty()) {
            fecha = LocalDate.now().toString();
        }
        String sql = "SELECT crear_publicacion(?, ?, ?, ?::date)";
        jdbcTemplate.queryForObject(sql, Object.class,
            req.getIdnegocio(),
            req.getContenido(),
            req.getDescripcion(),
            fecha
        );
    }

    // ========== MODIFICAR ==========
    public void modificar(String idpublicacion, PublicacionRequest req) {
        String fecha = req.getFechapublicacion();
        if (fecha == null || fecha.isEmpty()) {
            fecha = LocalDate.now().toString();
        }
        String sql = "SELECT modificar_publicaciones(?, ?, ?, ?::date)";
        jdbcTemplate.queryForObject(sql, Object.class,
            idpublicacion,
            req.getContenido(),
            req.getDescripcion(),
            fecha
        );
    }

    // ========== ELIMINAR ==========
    public void eliminar(String idpublicacion) {
        String sql = "SELECT eliminar_publicacion(?)";
        jdbcTemplate.queryForObject(sql, Object.class, idpublicacion);
    }
}