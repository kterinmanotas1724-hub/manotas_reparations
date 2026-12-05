package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dao.UsuarioDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * ==========================================================================
 * Servidor API REST: Servicio Web de Autenticación y Registro
 * Proyecto: Manotas Reparations (Taller de Latonería, Pintura y Soldadura)
 * Evidencia: GA7-220501096-AA5-EV01 - Diseño y desarrollo de servicios web
 * ==========================================================================
 */
@WebServlet("/api/auth/login")
public class AuthApiServlet extends HttpServlet {

    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final Gson gson = new Gson();

    /**
     * Clase interna para mapear la estructura JSON del cuerpo de la petición (Request Body).
     */
    private static class LoginRequest {
        String usuario;
        String contrasena;
    }

    /**
     * Método POST: Servicio web para el inicio de sesión.
     * Recibe un JSON con usuario y contraseña, valida credenciales y retorna éxito o error.
     *
     * @param request  Objeto HttpServletRequest que contiene la petición HTTP.
     * @param response Objeto HttpServletResponse para enviar la respuesta JSON.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LoginRequest loginReq;
        try {
            // Lee y deserializa el JSON enviado por el cliente (Front-end o Postman)
            loginReq = leerBodyJson(request, LoginRequest.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        // Validación 1: Verificar que el cuerpo de la petición no esté vacío
        if (loginReq == null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El cuerpo de la petición no puede estar vacío", null));
            return;
        }

        // Validación 2: Verificar que el campo usuario sea obligatorio
        if (loginReq.usuario == null || loginReq.usuario.trim().isEmpty()) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El campo 'usuario' es obligatorio", null));
            return;
        }

        // Validación 3: Verificar que el campo contraseña sea obligatorio
        if (loginReq.contrasena == null || loginReq.contrasena.trim().isEmpty()) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El campo 'contrasena' es obligatorio", null));
            return;
        }

        // Proceso de autenticación consultando la capa DAO contra la Base de Datos MySQL
        Map<String, Object> datosUsuario = usuarioDao.autenticar(loginReq.usuario, loginReq.contrasena);

        // Verificación del resultado de autenticación
        if (datosUsuario == null) {
            // Respuesta en caso de error de autenticación (Credenciales incorrectas)
            enviarJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    new ApiResponse(false, "Error en la autenticación: Usuario o contraseña incorrectos", null));
            return;
        }

        // Respuesta en caso de autenticación satisfactoria (Código HTTP 200 OK)
        enviarJson(response, HttpServletResponse.SC_OK,
                new ApiResponse(true, "Autenticación satisfactoria. ¡Bienvenido al sistema!", datosUsuario));
    }

    /**
     * Método auxiliar para leer el flujo de datos (Stream) del Request Body y convertirlo a objeto Java.
     */
    private <T> T leerBodyJson(HttpServletRequest request, Class<T> clase) throws IOException {
        request.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
        }
        if (sb.toString().trim().isEmpty()) {
            return null;
        }
        return gson.fromJson(sb.toString(), clase);
    }

    /**
     * Método auxiliar para enviar respuestas HTTP estructuradas en formato JSON.
     */
    private void enviarJson(HttpServletResponse response, int statusCode, ApiResponse body) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.print(gson.toJson(body));
            out.flush();
        }
    }
}