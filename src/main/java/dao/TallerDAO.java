package dao;

import connection.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TallerDAO {

    // ==================== CATÁLOGO: EMPLEADOS ====================
    public List<Map<String, Object>> listarEmpleados() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_empleado, nombre, cargo FROM empleados ORDER BY nombre ASC";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("idEmpleado", rs.getInt("id_empleado"));
                    item.put("nombre", rs.getString("nombre"));
                    item.put("cargo", rs.getString("cargo"));
                    lista.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarEmpleados: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertarEmpleado(String nombre, String cargo) {
        String sql = "INSERT INTO empleados (nombre, cargo) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nombre.trim());
                ps.setString(2, cargo.trim());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error insertarEmpleado: " + e.getMessage());
            return false;
        }
    }

    // ==================== CATÁLOGO: SERVICIOS ====================
    public List<Map<String, Object>> listarServicios() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_servicio, descripcion, precio FROM servicios ORDER BY descripcion ASC";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("idServicio", rs.getInt("id_servicio"));
                    item.put("descripcion", rs.getString("descripcion"));
                    item.put("precio", rs.getDouble("precio"));
                    lista.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarServicios: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertarServicio(String descripcion, double precio) {
        String sql = "INSERT INTO servicios (descripcion, precio) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, descripcion.trim());
                ps.setDouble(2, precio);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error insertarServicio: " + e.getMessage());
            return false;
        }
    }

    // ==================== CATÁLOGO: MATERIALES / REPUESTOS ====================
    public List<Map<String, Object>> listarMateriales() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_material, nombre, unidad, precio_unitario FROM materiales ORDER BY nombre ASC";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("idMaterial", rs.getInt("id_material"));
                    item.put("nombre", rs.getString("nombre"));
                    item.put("unidad", rs.getString("unidad"));
                    item.put("precioUnitario", rs.getDouble("precio_unitario"));
                    lista.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarMateriales: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertarMaterial(String nombre, String unidad, double precioUnitario) {
        String sql = "INSERT INTO materiales (nombre, unidad, precio_unitario) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nombre.trim());
                ps.setString(2, unidad.trim());
                ps.setDouble(3, precioUnitario);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error insertarMaterial: " + e.getMessage());
            return false;
        }
    }

    // ==================== ASIGNACIÓN DE TÉCNICOS A ORDEN ====================
    public List<Map<String, Object>> listarTecnicosDeOrden(int idOrden) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT a.id_asignacion, e.id_empleado, e.nombre, e.cargo " +
                "FROM asignacion_empleado a " +
                "INNER JOIN empleados e ON a.id_empleado = e.id_empleado " +
                "WHERE a.id_orden = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("idAsignacion", rs.getInt("id_asignacion"));
                        item.put("idEmpleado", rs.getInt("id_empleado"));
                        item.put("nombre", rs.getString("nombre"));
                        item.put("cargo", rs.getString("cargo"));
                        lista.add(item);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarTecnicosDeOrden: " + e.getMessage());
        }
        return lista;
    }

    public String asignarTecnico(int idOrden, int idEmpleado) {
        String checkSql = "SELECT COUNT(*) FROM asignacion_empleado WHERE id_orden = ? AND id_empleado = ?";
        String insertSql = "INSERT INTO asignacion_empleado (id_orden, id_empleado) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return "Error de conexión a la base de datos";
            try (PreparedStatement check = con.prepareStatement(checkSql)) {
                check.setInt(1, idOrden);
                check.setInt(2, idEmpleado);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Este técnico ya está asignado a la orden #" + idOrden;
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, idOrden);
                ps.setInt(2, idEmpleado);
                return ps.executeUpdate() > 0 ? null : "No se pudo asignar el técnico";
            }
        } catch (SQLException e) {
            return "Error SQL al asignar técnico: " + e.getMessage();
        }
    }

    public boolean quitarTecnico(int idAsignacion) {
        String sql = "DELETE FROM asignacion_empleado WHERE id_asignacion = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idAsignacion);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // ==================== DETALLE DE SERVICIOS EN ORDEN ====================
    public List<Map<String, Object>> listarServiciosDeOrden(int idOrden) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT d.id_detalle, d.id_servicio, s.descripcion, s.precio, d.cantidad, d.subtotal " +
                "FROM detalle_orden d " +
                "INNER JOIN servicios s ON d.id_servicio = s.id_servicio " +
                "WHERE d.id_orden = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("idDetalle", rs.getInt("id_detalle"));
                        item.put("idServicio", rs.getInt("id_servicio"));
                        item.put("descripcion", rs.getString("descripcion"));
                        item.put("precio", rs.getDouble("precio"));
                        item.put("cantidad", rs.getInt("cantidad"));
                        item.put("subtotal", rs.getDouble("subtotal"));
                        lista.add(item);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarServiciosDeOrden: " + e.getMessage());
        }
        return lista;
    }

    public boolean agregarServicioOrden(int idOrden, int idServicio, int cantidad) {
        String sql = "INSERT INTO detalle_orden (id_orden, id_servicio, cantidad, subtotal) " +
                "SELECT ?, id_servicio, ?, (precio * ?) FROM servicios WHERE id_servicio = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                ps.setInt(2, cantidad);
                ps.setInt(3, cantidad);
                ps.setInt(4, idServicio);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error agregarServicioOrden: " + e.getMessage());
            return false;
        }
    }

    public boolean quitarServicioOrden(int idDetalle) {
        String sql = "DELETE FROM detalle_orden WHERE id_detalle = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idDetalle);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // ==================== REPUESTOS / MATERIALES USADOS EN ORDEN ====================
    public List<Map<String, Object>> listarMaterialesDeOrden(int idOrden) {
        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT u.id_usomaterial, u.id_material, m.nombre, m.unidad, m.precio_unitario, " +
                "u.cantidad_utilizada, (u.cantidad_utilizada * m.precio_unitario) AS subtotal " +
                "FROM uso_material u " +
                "INNER JOIN materiales m ON u.id_material = m.id_material " +
                "WHERE u.id_orden = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return lista;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("idUsoMaterial", rs.getInt("id_usomaterial"));
                        item.put("idMaterial", rs.getInt("id_material"));
                        item.put("nombre", rs.getString("nombre"));
                        item.put("unidad", rs.getString("unidad"));
                        item.put("precioUnitario", rs.getDouble("precio_unitario"));
                        item.put("cantidadUtilizada", rs.getDouble("cantidad_utilizada"));
                        item.put("subtotal", rs.getDouble("subtotal"));
                        lista.add(item);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarMaterialesDeOrden: " + e.getMessage());
        }
        return lista;
    }

    public boolean agregarMaterialOrden(int idOrden, int idMaterial, double cantidad) {
        String sql = "INSERT INTO uso_material (id_orden, id_material, cantidad_utilizada) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idOrden);
                ps.setInt(2, idMaterial);
                ps.setDouble(3, cantidad);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error agregarMaterialOrden: " + e.getMessage());
            return false;
        }
    }

    public boolean quitarMaterialOrden(int idUsoMaterial) {
        String sql = "DELETE FROM uso_material WHERE id_usomaterial = ?";
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idUsoMaterial);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // ==================== RESUMEN POR ORDEN (TÉCNICOS Y TOTAL) ====================
    public Map<Integer, Map<String, Object>> obtenerResumenPorOrden() {
        Map<Integer, Map<String, Object>> resumen = new HashMap<>();
        try (Connection con = Conexion.getConexion()) {
            if (con == null) return resumen;

            // 1. Técnicos agrupados por orden
            String sqlTec = "SELECT a.id_orden, e.nombre, e.cargo FROM asignacion_empleado a " +
                    "INNER JOIN empleados e ON a.id_empleado = e.id_empleado";
            try (PreparedStatement ps = con.prepareStatement(sqlTec);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idOrd = rs.getInt("id_orden");
                    resumen.putIfAbsent(idOrd, crearEntradaResumen());
                    @SuppressWarnings("unchecked")
                    List<String> tecs = (List<String>) resumen.get(idOrd).get("tecnicos");
                    tecs.add(rs.getString("nombre") + " (" + rs.getString("cargo") + ")");
                }
            }

            // 2. Total servicios por orden
            String sqlServ = "SELECT id_orden, COALESCE(SUM(subtotal), 0) AS total_serv FROM detalle_orden GROUP BY id_orden";
            try (PreparedStatement ps = con.prepareStatement(sqlServ);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idOrd = rs.getInt("id_orden");
                    resumen.putIfAbsent(idOrd, crearEntradaResumen());
                    double actual = (double) resumen.get(idOrd).get("total");
                    resumen.get(idOrd).put("total", actual + rs.getDouble("total_serv"));
                }
            }

            // 3. Total materiales por orden
            String sqlMat = "SELECT u.id_orden, COALESCE(SUM(u.cantidad_utilizada * m.precio_unitario), 0) AS total_mat " +
                    "FROM uso_material u INNER JOIN materiales m ON u.id_material = m.id_material " +
                    "GROUP BY u.id_orden";
            try (PreparedStatement ps = con.prepareStatement(sqlMat);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idOrd = rs.getInt("id_orden");
                    resumen.putIfAbsent(idOrd, crearEntradaResumen());
                    double actual = (double) resumen.get(idOrd).get("total");
                    resumen.get(idOrd).put("total", actual + rs.getDouble("total_mat"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtenerResumenPorOrden: " + e.getMessage());
        }
        return resumen;
    }

    private Map<String, Object> crearEntradaResumen() {
        Map<String, Object> m = new HashMap<>();
        m.put("tecnicos", new ArrayList<String>());
        m.put("total", 0.0);
        return m;
    }
}