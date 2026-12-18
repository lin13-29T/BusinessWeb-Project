package com.businessweb.backend.repository;

import com.businessweb.backend.dto.NegocioRequest;
import com.businessweb.backend.dto.NegocioResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.PreparedStatementCallback;

import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

@Repository
public class NegocioRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public NegocioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ========== MAPPER CON JOIN (para listarTodos, buscarPorId, buscarPorNombre) ==========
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

    // ========== MAPPER SIN JOIN (para reportes que usan funciones SQL) ==========
    private final RowMapper<NegocioResponse> negocioMapperReportes = (ResultSet rs, int rowNum) -> {
        NegocioResponse n = new NegocioResponse();
        n.setIdnegocio(rs.getString("idnegocio"));
        n.setNombre(rs.getString("nombre"));
        n.setDescripcion(rs.getString("descripcion"));
        n.setLogo(rs.getString("logo"));
        n.setTipo(rs.getString("tipo"));
        // No llamamos a setTipoNombre porque la función SQL no lo devuelve
        n.setCuentaadmin(rs.getString("cuentaadmin"));
        n.setUbicacion(rs.getString("ubicacion"));
        return n;
    };

    // SELECT base con JOIN para traer el nombre del tipo
    private static final String SELECT_BASE =
        "SELECT n.idnegocio, n.nombre, n.descripcion, n.logo, " +
        "       n.tipo, t.nombre AS tipo_nombre, n.cuentaadmin, n.ubicacion " +
        "FROM negocio n " +
        "LEFT JOIN tiponegocio t ON t.id = n.tipo ";

    // ========== LECTURA ==========
    public List<NegocioResponse> listarTodos() {
        return jdbcTemplate.query(SELECT_BASE + "ORDER BY n.nombre", negocioMapper);
    }

    public NegocioResponse buscarPorId(String id) {
        List<NegocioResponse> resultados = jdbcTemplate.query(
            SELECT_BASE + "WHERE n.idnegocio = ?", negocioMapper, id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public List<NegocioResponse> listarPorTipo(String tipo) {
        return jdbcTemplate.query(
            SELECT_BASE + "WHERE n.tipo = ? ORDER BY n.nombre", negocioMapper, tipo);
    }

    public List<NegocioResponse> buscarPorNombre(String texto) {
        return jdbcTemplate.query(
            SELECT_BASE + "WHERE LOWER(n.nombre) LIKE LOWER(?) ORDER BY n.nombre",
            negocioMapper, "%" + texto + "%");
    }

    public List<NegocioResponse> buscarGlobal(String texto) {
        String sql = "SELECT n.idnegocio, n.nombre, n.descripcion, n.logo, " +
                     "       n.tipo, t.nombre AS tipo_nombre, n.cuentaadmin, n.ubicacion " +
                     "FROM negocio n " +
                     "LEFT JOIN tiponegocio t ON t.id = n.tipo " +
                     "WHERE LOWER(n.nombre) LIKE LOWER(?) " +
                     "   OR LOWER(n.descripcion) LIKE LOWER(?) " +
                     "   OR LOWER(n.ubicacion) LIKE LOWER(?) " +
                     "ORDER BY n.nombre";
        String patron = "%" + texto + "%";
        return jdbcTemplate.query(sql, negocioMapper, patron, patron, patron);
    }

    // ========== CREAR ==========
    public void crear(String nombre, String descripcion, String logo,
                      String tipo, String ubicacion, String cuentaadmin) {
        String sql = "SELECT crear_negocio(?, ?, ?, ?, ?, ?)";
        jdbcTemplate.queryForObject(sql, Object.class,
            nombre, descripcion, logo, tipo, ubicacion, cuentaadmin);
    }

    
   // ========== MODIFICAR ==========
public int modificar(String idnegocio, NegocioRequest req) {
    String sql = "SELECT modificar_negocio(?, ?, ?, ?, ?, ?)";
    jdbcTemplate.execute(sql, (PreparedStatementCallback<Object>) ps -> {
        ps.setString(1, idnegocio);
        ps.setString(2, req.getNombre());
        ps.setString(3, req.getDescripcion());
        ps.setString(4, req.getLogo());      // puede ser null
        ps.setString(5, req.getUbicacion());
        ps.setString(6, req.getTipo());
        return ps.execute();
    });
    return 1;
}

    // ========== ELIMINAR ==========
    public int eliminar(String idnegocio) {
        String sql = "SELECT eliminar_negocio(?)";
        jdbcTemplate.queryForObject(sql, Object.class, idnegocio);
        return 1;
    }

    // ========== FUNCIONES SQL DE FILTRADO / REPORTES ==========

    public List<NegocioResponse> porTipo(String tipo) {
        String sql = "SELECT * FROM negocios_por_tipo(?) " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, cuentaadmin VARCHAR)";
        return jdbcTemplate.query(sql, negocioMapperReportes, tipo);
    }

    public List<NegocioResponse> porUbicacion(String ubicacion) {
        String sql = "SELECT * FROM negocios_por_ubicacion(?) " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, cuentaadmin VARCHAR)";
        return jdbcTemplate.query(sql, negocioMapperReportes, ubicacion);
    }

    public List<NegocioResponse> porUbicacionTipo(String ubicacion, String tipo) {
        String sql = "SELECT * FROM negocios_por_ubicacion_tipo(?, ?) " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, cuentaadmin VARCHAR)";
        return jdbcTemplate.query(sql, negocioMapperReportes, ubicacion, tipo);
    }

    public List<NegocioResponse> porServicio(String idservicio) {
        String sql = "SELECT * FROM negocios_por_servicio(?) " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, cuentaadmin VARCHAR)";
        return jdbcTemplate.query(sql, negocioMapperReportes, idservicio);
    }

    public List<Map<String, Object>> masValorados(int limite) {
        String sql = "SELECT * FROM negocios_mas_valorados(?) " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, " +
                     "promedio_estrellas NUMERIC, total_resennas BIGINT)";
        return jdbcTemplate.queryForList(sql, limite);
    }

    public List<Map<String, Object>> conResennas() {
        String sql = "SELECT * FROM negocios_con_resennas() " +
                     "AS (idnegocio VARCHAR, nombre VARCHAR, descripcion VARCHAR, logo VARCHAR, " +
                     "tipo VARCHAR, ubicacion VARCHAR, cuentaadmin VARCHAR, " +
                     "total_resennas BIGINT, promedio_estrellas NUMERIC)";
        return jdbcTemplate.queryForList(sql);
    }
    
    // ========== REPORTES DE RESEÑAS ==========

public List<Map<String, Object>> resennasPorNegocio(String idnegocio) {
    String sql = "SELECT * FROM resennas_por_negocio(?) " +
                 "AS (id VARCHAR, idnegocio VARCHAR, idusuario VARCHAR, " +
                 "opinion VARCHAR, cantidadestrellas INTEGER)";
    return jdbcTemplate.queryForList(sql, idnegocio);
}

// ========== REPORTES DE PROMOCIONES ==========

public List<Map<String, Object>> promocionesEntreFechas(String inicio, String fin) {
    String sql = "SELECT * FROM promociones_entre_fechas(?::date, ?::date) " +
                 "AS (idpromocion VARCHAR, idnegocio VARCHAR, descripcion VARCHAR, " +
                 "fechainicio DATE, fechafin DATE)";
    return jdbcTemplate.queryForList(sql, inicio, fin);
}
}