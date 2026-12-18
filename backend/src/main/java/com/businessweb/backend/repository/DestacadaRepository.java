package com.businessweb.backend.repository;

import com.businessweb.backend.dto.DestacadaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class DestacadaRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public DestacadaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<DestacadaResponse> mapper = (ResultSet rs, int rowNum) -> {
        DestacadaResponse d = new DestacadaResponse();
        d.setIdpublicacion(rs.getString("idpublicacion"));
        d.setIdnegocio(rs.getString("idnegocio"));
        d.setNombreNegocio(rs.getString("nombre_negocio"));
        d.setDescripcion(rs.getString("descripcion"));
        d.setContenido(rs.getString("contenido"));
        d.setFechapublicacion(rs.getString("fechapublicacion"));
        d.setCantidadlikes(rs.getInt("cantidadlikes"));
        return d;
    };

    public List<DestacadaResponse> listarTodas() {
        String sql = "SELECT d.idpublicacion, d.cantidadlikes, " +
                     "       p.idnegocio, p.descripcion, p.contenido, p.fechapublicacion, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM destacadas d " +
                     "INNER JOIN publicacion p ON p.idpublicacion = d.idpublicacion " +
                     "LEFT JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "ORDER BY d.cantidadlikes DESC";
        return jdbcTemplate.query(sql, mapper);
    }
}