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

@WebServlet("/api/auth/login")
public class AuthApiServlet extends HttpServlet {

    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final Gson gson = new Gson();

    private static class LoginRequest {
        String usuario;
        String contrasena;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        LoginRequest loginReq;
        try {
            loginReq = leerBodyJson(request, LoginRequest.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        if (loginReq == null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El cuerpo de la petición no puede estar vacío", null));
            return;
        }
        if (loginReq.usuario == null || loginReq.usuario.trim().isEmpty()) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El campo 'usuario' es obligatorio", null));
            return;
        }
        if (loginReq.contrasena == null || loginReq.contrasena.trim().isEmpty()) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El campo 'contrasena' es obligatorio", null));
            return;
        }

        Map<String, Object> datosUsuario = usuarioDao.autenticar(loginReq.usuario, loginReq.contrasena);
        if (datosUsuario == null) {
            enviarJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    new ApiResponse(false, "Usuario o contraseña incorrectos", null));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_OK,
                new ApiResponse(true, "Inicio de sesión exitoso", datosUsuario));
    }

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