package com.businessweb.backend.repository;

import com.businessweb.backend.dto.ProductoRequest;
import com.businessweb.backend.dto.ProductoResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.PreparedStatementCallback;
import java.math.BigDecimal;
import java.sql.PreparedStatement;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class ProductoRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ProductoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ProductoResponse> mapper = (ResultSet rs, int rowNum) -> {
        ProductoResponse p = new ProductoResponse();
        p.setIdproducto(rs.getString("idproducto"));
        p.setNombre(rs.getString("nombre"));
        p.setIdnegocio(rs.getString("idnegocio"));
        p.setFoto(rs.getString("foto"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getDouble("precio"));
        p.setEstado(rs.getString("estado"));
        return p;
    };

    // ========== LECTURA ==========
    public List<ProductoResponse> porNegocio(String idnegocio) {
        String sql = "SELECT idproducto, nombre, idnegocio, foto, descripcion, precio, estado " +
                     "FROM producto WHERE idnegocio = ? " +
                     "ORDER BY nombre";
        return jdbcTemplate.query(sql, mapper, idnegocio);
    }

    public ProductoResponse buscarPorId(String idproducto) {
        String sql = "SELECT idproducto, nombre, idnegocio, foto, descripcion, precio, estado " +
                     "FROM producto WHERE idproducto = ?";
        List<ProductoResponse> resultados = jdbcTemplate.query(sql, mapper, idproducto);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // ========== CREAR ==========
    public void crear(ProductoRequest req) {
        String sql = "SELECT crear_producto(?, ?, ?, ?, ?, ?)";
        jdbcTemplate.queryForObject(sql, Object.class,
            req.getNombre(),
            req.getIdnegocio(),
            req.getFoto() != null ? req.getFoto() : "",
            req.getDescripcion(),
            req.getPrecio().intValue(),
            req.getEstado()
        );
    }

    // ========== MODIFICAR ==========
   // ========== MODIFICAR ==========
public int modificar(String idproducto, ProductoRequest req) {
    String sql = "SELECT modificar_producto(?, ?, ?, ?, ?, ?)";
    jdbcTemplate.execute(sql, (PreparedStatementCallback<Object>) ps -> {
        ps.setString(1, idproducto);
        ps.setString(2, req.getNombre());
        ps.setString(3, req.getFoto());       
        ps.setString(4, req.getDescripcion());
        ps.setBigDecimal(5, BigDecimal.valueOf(req.getPrecio()));   
        ps.setString(6, req.getEstado());
        return ps.execute();
    });
    return 1;
}

    // ========== ELIMINAR ==========
    public void eliminar(String idproducto) {
        String sql = "SELECT eliminar_producto(?)";
        jdbcTemplate.queryForObject(sql, Object.class, idproducto);
    }
}