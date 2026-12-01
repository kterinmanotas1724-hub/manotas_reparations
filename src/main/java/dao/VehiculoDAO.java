package dao;

import connection.Conexion;
import model.Vehiculos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    // ==================== INSERTAR ====================
    public boolean insertar(Vehiculos vehiculo) {
        String sql = "INSERT INTO vehiculos (placa, marca, modelo, id_cliente) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, vehiculo.getPlaca().toUpperCase().trim());
                ps.setString(2, vehiculo.getMarca());
                ps.setString(3, vehiculo.getModelo());
                ps.setInt(4, vehiculo.getIdCliente());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar vehículo: " + e.getMessage());
            return false;
        }
    }

    // ==================== LISTAR TODOS ====================
    public List<Vehiculos> listar() {
        List<Vehiculos> lista = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos ORDER BY id_vehiculo DESC";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    lista.add(mapearVehiculo(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar vehículos: " + e.getMessage());
        }
        return lista;
    }

    // ==================== LISTAR POR CLIENTE ====================
    public List<Vehiculos> listarPorCliente(int idCliente) {
        List<Vehiculos> lista = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos WHERE id_cliente = ? ORDER BY id_vehiculo DESC";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idCliente);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearVehiculo(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar vehículos por cliente: " + e.getMessage());
        }
        return lista;
    }

    // ==================== OBTENER POR ID ====================
    public Vehiculos obtenerPorId(int idVehiculo) {
        String sql = "SELECT * FROM vehiculos WHERE id_vehiculo = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idVehiculo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearVehiculo(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar vehículo por ID: " + e.getMessage());
        }
        return null;
    }

    // ==================== VALIDAR PLACA DUPLICADA ====================
    public boolean existePlaca(String placa, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE UPPER(placa) = UPPER(?) AND id_vehiculo <> ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, placa.trim());
                ps.setInt(2, idExcluir);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al validar placa: " + e.getMessage());
        }
        return false;
    }

    // ==================== ACTUALIZAR ====================
    public boolean actualizar(Vehiculos vehiculo) {
        String sql = "UPDATE vehiculos SET placa = ?, marca = ?, modelo = ?, id_cliente = ? WHERE id_vehiculo = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, vehiculo.getPlaca().toUpperCase().trim());
                ps.setString(2, vehiculo.getMarca());
                ps.setString(3, vehiculo.getModelo());
                ps.setInt(4, vehiculo.getIdCliente());
                ps.setInt(5, vehiculo.getIdVehiculo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al actualizar vehículo: " + e.getMessage());
            return false;
        }
    }

    // ==================== ELIMINAR ====================
    public boolean eliminar(int idVehiculo) {
        String sql = "DELETE FROM vehiculos WHERE id_vehiculo = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idVehiculo);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar vehículo: " + e.getMessage());
            return false;
        }
    }

    private Vehiculos mapearVehiculo(ResultSet rs) throws SQLException {
        Vehiculos v = new Vehiculos();
        v.setIdVehiculo(rs.getInt("id_vehiculo"));
        v.setPlaca(rs.getString("placa"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setIdCliente(rs.getInt("id_cliente"));
        return v;
    }
}