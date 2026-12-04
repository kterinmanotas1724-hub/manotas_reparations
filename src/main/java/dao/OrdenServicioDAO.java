package dao;

import connection.Conexion;
import model.OrdenServicio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrdenServicioDAO {

    public List<OrdenServicio> listar() {
        List<OrdenServicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_servicios ORDER BY id_orden DESC";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearOrden(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar órdenes de servicio: " + e.getMessage());
        }
        return lista;
    }

    public List<OrdenServicio> listarPorEstado(String estado) {
        List<OrdenServicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_servicios WHERE LOWER(estado) = LOWER(?) ORDER BY id_orden DESC";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, estado.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearOrden(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al filtrar órdenes por estado: " + e.getMessage());
        }
        return lista;
    }

    public OrdenServicio obtenerPorId(int idOrden) {
        String sql = "SELECT * FROM orden_servicios WHERE id_orden = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearOrden(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar orden por ID: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(OrdenServicio orden) {
        String sql = "INSERT INTO orden_servicios (fecha_ingreso, fecha_estimada, estado, id_cliente, id_vehiculo) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, Date.valueOf(orden.getFechaIngreso().trim()));
                if (orden.getFechaEstimada() != null && !orden.getFechaEstimada().trim().isEmpty()) {
                    ps.setDate(2, Date.valueOf(orden.getFechaEstimada().trim()));
                } else {
                    ps.setNull(2, Types.DATE);
                }
                ps.setString(3, orden.getEstado().trim());
                ps.setInt(4, orden.getIdCliente());
                ps.setInt(5, orden.getIdVehiculo());

                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            orden.setIdOrden(keys.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar orden de servicio: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizar(OrdenServicio orden) {
        String sql = "UPDATE orden_servicios SET fecha_ingreso = ?, fecha_estimada = ?, estado = ?, id_cliente = ?, id_vehiculo = ? WHERE id_orden = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(orden.getFechaIngreso().trim()));
                if (orden.getFechaEstimada() != null && !orden.getFechaEstimada().trim().isEmpty()) {
                    ps.setDate(2, Date.valueOf(orden.getFechaEstimada().trim()));
                } else {
                    ps.setNull(2, Types.DATE);
                }
                ps.setString(3, orden.getEstado().trim());
                ps.setInt(4, orden.getIdCliente());
                ps.setInt(5, orden.getIdVehiculo());
                ps.setInt(6, orden.getIdOrden());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al actualizar orden de servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idOrden) {
        String sql = "DELETE FROM orden_servicios WHERE id_orden = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar orden de servicio: " + e.getMessage());
            return false;
        }
    }

    private OrdenServicio mapearOrden(ResultSet rs) throws SQLException {
        OrdenServicio o = new OrdenServicio();
        o.setIdOrden(rs.getInt("id_orden"));
        Date fecha = rs.getDate("fecha_ingreso");
        o.setFechaIngreso(fecha != null ? fecha.toString() : null);
        Date fechaEst = rs.getDate("fecha_estimada");
        o.setFechaEstimada(fechaEst != null ? fechaEst.toString() : null);
        o.setEstado(rs.getString("estado"));
        o.setIdCliente(rs.getInt("id_cliente"));
        o.setIdVehiculo(rs.getInt("id_vehiculo"));
        return o;
    }
}