package com.taller.dao;

import com.taller.db.ConexionDB;
import com.taller.exception.RepuestoException;
import com.taller.model.Filtro;
import com.taller.model.Neumatico;
import com.taller.model.Repuesto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepuestoDAOImpl implements RepuestoDAO {

    private static final String INSERT =
            "INSERT INTO repuesto (tipo, es_original, descripcion, anio_compatible, precio, "
                    + "es_reutilizable, tipo_filtro, es_radial, rodado) VALUES (?,?,?,?,?,?,?,?,?)";

    private static final String UPDATE =
            "UPDATE repuesto SET tipo=?, es_original=?, descripcion=?, anio_compatible=?, precio=?, "
                    + "es_reutilizable=?, tipo_filtro=?, es_radial=?, rodado=? WHERE id=?";



    private static final String DELETE = "DELETE FROM repuesto WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM repuesto ORDER BY id";
    private static final String SELECT_BY_ID = "SELECT * FROM repuesto WHERE id=?";



    @Override
    public Repuesto insertar(Repuesto repuesto) throws RepuestoException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, new String[]{"ID"})) {
            asignarParametros(ps, repuesto);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    repuesto.setId(keys.getLong(1));
                }
            }
            return repuesto;
        } catch (SQLException e) {
            throw new RepuestoException("Error al insertar el repuesto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Repuesto repuesto) throws RepuestoException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            asignarParametros(ps, repuesto);
            ps.setLong(10, repuesto.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepuestoException("Error al actualizar el repuesto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(Long id) throws RepuestoException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RepuestoException("Error al eliminar el repuesto: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Repuesto> listar() throws RepuestoException {
        List<Repuesto> lista = new ArrayList<>();
        try (Connection con = ConexionDB.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SELECT_ALL)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RepuestoException("Error al listar los repuestos: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Repuesto> buscarPorId(Long id) throws RepuestoException {
        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepuestoException("Error al buscar el repuesto: " + e.getMessage(), e);
        }
    }


    /** Parámetros 1 a 9, comunes a INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement ps, Repuesto r) throws SQLException {
        ps.setString(1, r.getTipo().toUpperCase());
        ps.setInt(2, r.getEsOriginal() ? 1 : 0);
        ps.setString(3, r.getDescripcion());
        ps.setInt(4, r.getAnioModeloCompatible());
        ps.setDouble(5, r.getPrecio());

        if (r instanceof Filtro f) {
            ps.setInt(6, f.getEsReutilizable() ? 1 : 0);
            ps.setString(7, f.getTipoFiltro());
            ps.setNull(8, Types.NUMERIC);
            ps.setNull(9, Types.VARCHAR);
        } else if (r instanceof Neumatico n) {
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.VARCHAR);
            ps.setInt(8, n.getEsRadial() ? 1 : 0);
            ps.setString(9, n.getRodado());
        } else {
            throw new SQLException("Subclase de Repuesto no soportada: " + r.getClass().getName());
        }
    }

    private Repuesto mapear(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        boolean original = rs.getInt("es_original") == 1;
        String descripcion = rs.getString("descripcion");
        int anio = rs.getInt("anio_compatible");
        double precio = rs.getDouble("precio");
        String tipo = rs.getString("tipo");

        if ("FILTRO".equalsIgnoreCase(tipo)) {
            return new Filtro(id, original, descripcion, anio, precio,
                    rs.getInt("es_reutilizable") == 1, rs.getString("tipo_filtro"));
        }
        return new Neumatico(id, original, descripcion, anio, precio,
                rs.getInt("es_radial") == 1, rs.getString("rodado"));
    }
}
