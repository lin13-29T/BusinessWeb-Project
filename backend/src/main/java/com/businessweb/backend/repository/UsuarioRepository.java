package com.businessweb.backend.repository;

import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.dto.PublicacionResponse;
import com.businessweb.backend.dto.ResennaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ========== RESEÑAS ESCRITAS POR EL USUARIO ==========
    private final RowMapper<ResennaResponse> resennaMapper = (ResultSet rs, int rowNum) -> {
        ResennaResponse r = new ResennaResponse();
        r.setId(rs.getString("id"));
        r.setIdnegocio(rs.getString("idnegocio"));
        r.setNombreNegocio(rs.getString("nombre_negocio"));
        r.setIdusuario(rs.getString("idusuario"));
        r.setOpinion(rs.getString("opinion"));
        r.setCantidadestrellas(rs.getInt("cantidadestrellas"));
        return r;
    };

    public List<ResennaResponse> resennasDeUsuario(String nombreusuario) {
        String sql = "SELECT r.id, r.idnegocio, r.idusuario, r.opinion, r.cantidadestrellas, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM resenna r " +
                     "LEFT JOIN negocio n ON n.idnegocio = r.idnegocio " +
                     "WHERE r.idusuario = ? " +
                     "ORDER BY r.cantidadestrellas DESC";
        return jdbcTemplate.query(sql, resennaMapper, nombreusuario);
    }

    // ========== NEGOCIOS DEL USUARIO ==========
    private final RowMapper<NegocioResponse> negocioMapper = (ResultSet rs, int rowNum) -> {
        NegocioResponse n = new NegocioResponse();
        n.setIdnegocio(rs.getString("idnegocio"));
        n.setNombre(rs.getString("nombre"));
        n.setDescripcion(rs.getString("descripcion"));
        n.setLogo(rs.getString("logo"));
        n.setTipo(rs.getString("tipo"));
        n.setTipoNombre(rs.getString("tipo_nombre"));
        n.setCuentaadmin(rs.getString("cuentaadmin"));
        n.setUbicacion(rs.getString("ubicacion"));
        return n;
    };

    public List<NegocioResponse> negociosDeUsuario(String nombreusuario) {
        String sql = "SELECT n.idnegocio, n.nombre, n.descripcion, n.logo, " +
                     "       n.tipo, t.nombre AS tipo_nombre, n.cuentaadmin, n.ubicacion " +
                     "FROM negocio n " +
                     "LEFT JOIN tiponegocio t ON t.id = n.tipo " +
                     "WHERE n.cuentaadmin = ? " +
                     "ORDER BY n.nombre";
        return jdbcTemplate.query(sql, negocioMapper, nombreusuario);
    }

    // ========== PUBLICACIONES DE SUS NEGOCIOS ==========
    private final RowMapper<PublicacionResponse> publicacionMapper = (ResultSet rs, int rowNum) -> {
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

    public List<PublicacionResponse> publicacionesDeUsuario(String nombreusuario) {
        String sql = "SELECT p.idpublicacion, p.idnegocio, p.contenido, p.descripcion, " +
                     "       p.fechapublicacion, p.likes, " +
                     "       n.nombre AS nombre_negocio " +
                     "FROM publicacion p " +
                     "INNER JOIN negocio n ON n.idnegocio = p.idnegocio " +
                     "WHERE n.cuentaadmin = ? " +
                     "ORDER BY p.fechapublicacion DESC, p.idpublicacion DESC";
        return jdbcTemplate.query(sql, publicacionMapper, nombreusuario);
    }
}