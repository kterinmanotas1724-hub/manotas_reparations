package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dao.ClienteDAO;
import dao.OrdenServicioDAO;
import dao.VehiculoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.OrdenServicio;
import model.Vehiculos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@WebServlet("/api/ordenes/*")
public class OrdenServicioApiServlet extends HttpServlet {

    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final Gson gson = new Gson();

    private static final List<String> ESTADOS_VALIDOS = Arrays.asList(
            "Recibido", "En latoneria", "En soldadura", "En pintura", "Terminado", "Entregado"
    );

    // ==================== GET: Listar todas, filtrar por estado o buscar por ID ====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            String estadoParam = request.getParameter("estado");
            if (estadoParam != null && !estadoParam.trim().isEmpty()) {
                List<OrdenServicio> filtradas = ordenDAO.listarPorEstado(estadoParam);
                enviarJson(response, HttpServletResponse.SC_OK,
                        new ApiResponse(true, "Órdenes filtradas por estado obtenidas correctamente", filtradas));
                return;
            }

            List<OrdenServicio> lista = ordenDAO.listar();
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Lista de órdenes de servicio obtenida correctamente", lista));
            return;
        }

        Integer id = extraerId(pathInfo);
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El ID de la orden debe ser un número entero positivo", null));
            return;
        }

        OrdenServicio orden = ordenDAO.obtenerPorId(id);
        if (orden == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se encontró la orden de servicio con ID " + id, null));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_OK,
                new ApiResponse(true, "Orden de servicio encontrada", orden));
    }

    // ==================== POST: Crear orden de servicio ====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        OrdenServicio nuevaOrden;
        try {
            nuevaOrden = leerBodyJson(request, OrdenServicio.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarOrden(nuevaOrden);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        boolean insertada = ordenDAO.insertar(nuevaOrden);
        if (insertada) {
            enviarJson(response, HttpServletResponse.SC_CREATED,
                    new ApiResponse(true, "Orden de servicio creada exitosamente", nuevaOrden));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al guardar la orden en la base de datos", null));
        }
    }

    // ==================== PUT: Actualizar orden o cambiar su estado ====================
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/ordenes/1", null));
            return;
        }

        OrdenServicio existente = ordenDAO.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede actualizar: la orden con ID " + id + " no existe", null));
            return;
        }

        OrdenServicio datosActualizados;
        try {
            datosActualizados = leerBodyJson(request, OrdenServicio.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarOrden(datosActualizados);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        datosActualizados.setIdOrden(id);
        boolean actualizada = ordenDAO.actualizar(datosActualizados);
        if (actualizada) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Orden de servicio actualizada exitosamente", datosActualizados));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al actualizar la orden en la base de datos", null));
        }
    }

    // ==================== DELETE: Eliminar orden ====================
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/ordenes/1", null));
            return;
        }

        OrdenServicio existente = ordenDAO.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede eliminar: la orden con ID " + id + " no existe", null));
            return;
        }

        boolean eliminada = ordenDAO.eliminar(id);
        if (eliminada) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Orden de servicio eliminada exitosamente", null));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al eliminar la orden en la base de datos", null));
        }
    }

    // ==================== VALIDACIONES Y UTILIDADES ====================
    private String validarOrden(OrdenServicio o) {
        if (o == null) {
            return "El cuerpo de la petición no puede estar vacío.";
        }
        if (o.getFechaIngreso() == null || o.getFechaIngreso().trim().isEmpty()) {
            return "El campo 'fechaIngreso' es obligatorio (formato YYYY-MM-DD).";
        }
        try {
            LocalDate.parse(o.getFechaIngreso().trim());
        } catch (DateTimeParseException e) {
            return "El formato de 'fechaIngreso' es inválido. Use YYYY-MM-DD (ej: 2026-04-14).";
        }
        if (o.getEstado() == null || o.getEstado().trim().isEmpty()) {
            return "El campo 'estado' es obligatorio.";
        }
        String estadoNormalizado = null;
        for (String valido : ESTADOS_VALIDOS) {
            if (valido.equalsIgnoreCase(o.getEstado().trim())) {
                estadoNormalizado = valido;
                break;
            }
        }
        if (estadoNormalizado == null) {
            return "Estado inválido. Valores permitidos: " + String.join(", ", ESTADOS_VALIDOS);
        }
        o.setEstado(estadoNormalizado);

        if (o.getIdCliente() <= 0 || clienteDAO.obtenerPorId(o.getIdCliente()) == null) {
            return "El 'idCliente' no es válido o no existe en la base de datos.";
        }
        if (o.getIdVehiculo() <= 0) {
            return "El campo 'idVehiculo' es obligatorio y debe ser mayor a 0.";
        }
        Vehiculos vehiculo = vehiculoDAO.obtenerPorId(o.getIdVehiculo());
        if (vehiculo == null) {
            return "No existe un vehículo registrado con el idVehiculo " + o.getIdVehiculo() + ".";
        }
        if (vehiculo.getIdCliente() != o.getIdCliente()) {
            return "El vehículo con ID " + o.getIdVehiculo() + " no pertenece al cliente con ID " + o.getIdCliente() + ".";
        }
        return null;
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