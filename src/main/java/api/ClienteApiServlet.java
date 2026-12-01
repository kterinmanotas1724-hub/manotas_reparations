package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dao.ClienteDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Clientes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.regex.Pattern;

@WebServlet("/api/clientes/*")
public class ClienteApiServlet extends HttpServlet {

    private final ClienteDAO dao = new ClienteDAO();
    private final Gson gson = new Gson();
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // ==================== GET: Listar todos o buscar por ID ====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        // GET /api/clientes -> Listar todos
        if (pathInfo == null || pathInfo.equals("/")) {
            List<Clientes> lista = dao.listar();
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Lista de clientes obtenida correctamente", lista));
            return;
        }

        // GET /api/clientes/{id} -> Obtener uno por ID
        Integer id = extraerId(pathInfo);
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El ID del cliente debe ser un número entero positivo", null));
            return;
        }

        Clientes cliente = dao.obtenerPorId(id);
        if (cliente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se encontró el cliente con ID " + id, null));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_OK,
                new ApiResponse(true, "Cliente encontrado", cliente));
    }

    // ==================== POST: Crear un nuevo cliente ====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Clientes nuevoCliente;
        try {
            nuevoCliente = leerBodyJson(request, Clientes.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarCliente(nuevoCliente);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        boolean insertado = dao.insertar(nuevoCliente);
        if (insertado) {
            enviarJson(response, HttpServletResponse.SC_CREATED,
                    new ApiResponse(true, "Cliente registrado exitosamente", nuevoCliente));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al guardar el cliente en la base de datos", null));
        }
    }

    // ==================== PUT: Actualizar un cliente existente ====================
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/clientes/1", null));
            return;
        }

        Clientes existente = dao.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede actualizar: el cliente con ID " + id + " no existe", null));
            return;
        }

        Clientes datosActualizados;
        try {
            datosActualizados = leerBodyJson(request, Clientes.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarCliente(datosActualizados);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        datosActualizados.setId_cliente(id);
        boolean actualizado = dao.actualizar(datosActualizados);
        if (actualizado) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Cliente actualizado exitosamente", datosActualizados));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al actualizar el cliente en la base de datos", null));
        }
    }

    // ==================== DELETE: Eliminar un cliente ====================
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/clientes/1", null));
            return;
        }

        Clientes existente = dao.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede eliminar: el cliente con ID " + id + " no existe", null));
            return;
        }

        boolean eliminado = dao.eliminar(id);
        if (eliminado) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Cliente eliminado exitosamente", null));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al eliminar el cliente en la base de datos", null));
        }
    }

    // ==================== MÉTODOS DE VALIDACIÓN Y UTILIDAD ====================
    private String validarCliente(Clientes c) {
        if (c == null) {
            return "El cuerpo de la petición no puede estar vacío.";
        }
        if (estaVacio(c.getNombres()) || c.getNombres().trim().length() > 50) {
            return "El campo 'nombres' es obligatorio y máximo de 50 caracteres.";
        }
        if (estaVacio(c.getApellidos()) || c.getApellidos().trim().length() > 100) {
            return "El campo 'apellidos' es obligatorio y máximo de 100 caracteres.";
        }
        if (estaVacio(c.getDireccion()) || c.getDireccion().trim().length() > 50) {
            return "El campo 'direccion' es obligatorio y máximo de 50 caracteres.";
        }
        if (!estaVacio(c.getTelefono()) && !c.getTelefono().trim().matches("\\d{7,15}")) {
            return "El 'telefono' debe contener solo números (entre 7 y 15 dígitos).";
        }
        if (!estaVacio(c.getCorreo()) && (!EMAIL_PATTERN.matcher(c.getCorreo().trim()).matches() || c.getCorreo().trim().length() > 100)) {
            return "El formato del 'correo' electrónico no es válido o supera los 100 caracteres.";
        }
        return null;
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private Integer extraerId(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) return null;
        try {
            String limpio = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
            if (limpio.contains("/")) return null;
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            return null;
        }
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