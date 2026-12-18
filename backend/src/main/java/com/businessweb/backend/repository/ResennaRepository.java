package com.businessweb.backend.repository;

import com.businessweb.backend.dto.ResennaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class ResennaRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ResennaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ResennaResponse> mapper = (ResultSet rs, int rowNum) -> {
    ResennaResponse r = new ResennaResponse();
    r.setId(rs.getString("id"));
    r.setIdnegocio(rs.getString("idnegocio"));
    r.setNombreNegocio(rs.getString("nombre_negocio"));
    r.setIdusuario(rs.getString("idusuario"));
    r.setOpinion(rs.getString("opinion"));
    r.setCantidadestrellas(rs.getInt("cantidadestrellas"));
    return r;
};

public List<ResennaResponse> porNegocio(String idnegocio) {
    String sql = "SELECT r.id, r.idnegocio, r.idusuario, r.opinion, r.cantidadestrellas, " +
                 "       n.nombre AS nombre_negocio " +
                 "FROM resenna r " +
                 "LEFT JOIN negocio n ON n.idnegocio = r.idnegocio " +
                 "WHERE r.idnegocio = ? " +
                 "ORDER BY r.cantidadestrellas DESC";
    return jdbcTemplate.query(sql, mapper, idnegocio);
}

// ========== CREAR ==========
public void crear(String idnegocio, String idusuario, String opinion, Integer cantidadestrellas) {
    String sql = "SELECT crear_resenna(?, ?, ?, ?)";
    jdbcTemplate.queryForObject(sql, Object.class,
        idnegocio, idusuario, opinion, cantidadestrellas);
}

// ========== MODIFICAR ==========
public int modificar(String idresenna, String opinion, Integer cantidadestrellas) {
    String sql = "SELECT modificar_resennas(?, ?, ?)";
    jdbcTemplate.queryForObject(sql, Object.class,
        idresenna, opinion, cantidadestrellas);
    return 1;
}

// ========== ELIMINAR ==========
public int eliminar(String idresenna) {
    String sql = "SELECT eliminar_resennas(?)";
    jdbcTemplate.queryForObject(sql, Object.class, idresenna);
    return 1;
}

// ========== BUSCAR POR ID (útil después de crear) ==========
public ResennaResponse buscarPorId(String idresenna) {
    String sql = "SELECT r.id, r.idnegocio, r.idusuario, r.opinion, r.cantidadestrellas, " +
                 "       n.nombre AS nombre_negocio " +
                 "FROM resenna r " +
                 "LEFT JOIN negocio n ON n.idnegocio = r.idnegocio " +
                 "WHERE r.id = ?";
    List<ResennaResponse> resultados = jdbcTemplate.query(sql, mapper, idresenna);
    return resultados.isEmpty() ? null : resultados.get(0);
}
}