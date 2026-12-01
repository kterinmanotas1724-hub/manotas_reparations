package dao;

import connection.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase DAO para gestionar las consultas de autenticación de usuarios
 * Proyecto: manotas_reparations
 */
public class UsuarioDao {

    /**
     * Método para validar el inicio de sesión del usuario
     * @param usuario El nombre de usuario ingresado en la vista
     * @param contrasena La contraseña ingresada
     * @return boolean true si los datos son correctos, false en caso contrario
     */
    public boolean validarLogin(String usuario, String contrasena) {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contrasena = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, usuario);
                ps.setString(2, contrasena);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("¡Login exitoso para el usuario: " + rs.getString("nombre_completo") + "!");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al validar el login: " + e.getMessage());
        }

        return false;
    }

    /**
     * Método para la API REST: autentica y retorna los datos del usuario (sin contraseña)
     */
    public Map<String, Object> autenticar(String usuario, String contrasena) {
        String sql = "SELECT id, usuario, nombre_completo, rol FROM usuarios WHERE usuario = ? AND contrasena = ?";

        try (Connection con = Conexion.getConexion()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, usuario.trim());
                ps.setString(2, contrasena.trim());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Map<String, Object> datos = new HashMap<>();
                        datos.put("id", rs.getInt("id"));
                        datos.put("usuario", rs.getString("usuario"));
                        datos.put("nombreCompleto", rs.getString("nombre_completo"));
                        datos.put("rol", rs.getString("rol"));
                        return datos;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        }
        return null;
    }
}