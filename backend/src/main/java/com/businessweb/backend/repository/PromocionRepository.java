package com.businessweb.backend.repository;

import com.businessweb.backend.dto.PromocionRequest;
import com.businessweb.backend.dto.PromocionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class PromocionRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PromocionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PromocionResponse> mapperBasico = (ResultSet rs, int rowNum) -> {
        PromocionResponse p = new PromocionResponse();
        p.setIdpromocion(rs.getString("idpromocion"));
        p.setIdnegocio(rs.getString("idnegocio"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setFechainicio(rs.getString("fechainicio"));
        p.setFechafin(rs.getString("fechafin"));
        return p;
    };

    private final RowMapper<PromocionResponse> mapperConNegocio = (ResultSet rs, int rowNum) -> {
        PromocionResponse p = new PromocionResponse();
        p.setIdpromocion(rs.getString("idpromocion"));
        p.setIdnegocio(rs.getString("idnegocio"));
        p.setNombreNegocio(rs.getString("nombre_negocio"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setFechainicio(rs.getString("fechainicio"));
        p.setFechafin(rs.getString("fechafin"));
        return p;
    };

    // ========== LECTURA ==========
    public List<PromocionResponse> porNegocio(String idnegocio) {
        String sql = "SELECT idpromocion, idnegocio, descripcion, fechainicio, fechafin " +
                     "FROM promocion WHERE idnegocio = ? " +
                     "ORDER BY fechainicio DESC";
        return jdbcTemplate.query(sql, mapperBasico, idnegocio);
    }

    public List<PromocionResponse> listarTodas() {
        String sql = "SELECT p.idpromocion, p.idnegocio, p.descripcion, " +
                     "       p.fechainicio, p.fechafin, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM promocion p " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "ORDER BY p.fechainicio DESC";
        return jdbcTemplate.query(sql, mapperConNegocio);
    }

    public List<PromocionResponse> buscar(String texto) {
        String sql = "SELECT p.idpromocion, p.idnegocio, p.descripcion, " +
                     "       p.fechainicio, p.fechafin, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM promocion p " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "WHERE LOWER(p.descripcion) LIKE LOWER(?) " +
                     "ORDER BY p.fechainicio DESC " +
                     "LIMIT 10";
        return jdbcTemplate.query(sql, mapperConNegocio, "%" + texto + "%");
    }
    
    public List<PromocionResponse> listarVigentes() {
    String sql = "SELECT p.idpromocion, p.idnegocio, p.descripcion, " +
                 "       p.fechainicio, p.fechafin, " +
                 "       n.nombre AS nombre_negocio " +
                 "FROM promocion p " +
                 "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                 "WHERE p.fechafin >= CURRENT_DATE " +
                 "ORDER BY p.fechainicio DESC";
    return jdbcTemplate.query(sql, mapperConNegocio);
}

    // ========== CREAR ==========
    public void crear(PromocionRequest req) {
        String sql = "SELECT crear_promocion(?, ?, ?::date, ?::date)";
        jdbcTemplate.queryForObject(sql, Object.class,
            req.getIdnegocio(),
            req.getDescripcion(),
            req.getFechainicio(),
            req.getFechafin()
        );
    }

    // ========== MODIFICAR ==========
    public void modificar(String idpromocion, PromocionRequest req) {
        String sql = "SELECT modificar_promocion(?, ?, ?::date, ?::date)";
        jdbcTemplate.queryForObject(sql, Object.class,
            idpromocion,
            req.getDescripcion(),
            req.getFechainicio(),
            req.getFechafin()
        );
    }

    // ========== ELIMINAR ==========
    public void eliminar(String idpromocion) {
        String sql = "SELECT eliminar_promocion(?)";
        jdbcTemplate.queryForObject(sql, Object.class, idpromocion);
    }
}