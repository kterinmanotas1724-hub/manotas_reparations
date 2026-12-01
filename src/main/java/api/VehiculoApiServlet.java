package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import dao.ClienteDAO;
import dao.VehiculoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Vehiculos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/vehiculos/*")
public class VehiculoApiServlet extends HttpServlet {

    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final Gson gson = new Gson();

    // ==================== GET: Listar todos, filtrar por cliente o buscar por ID ====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        // GET /api/vehiculos o GET /api/vehiculos?idCliente=1
        if (pathInfo == null || pathInfo.equals("/")) {
            String idClienteParam = request.getParameter("idCliente");

            if (idClienteParam != null && !idClienteParam.trim().isEmpty()) {
                try {
                    int idCliente = Integer.parseInt(idClienteParam.trim());
                    if (idCliente <= 0) {
                        enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                                new ApiResponse(false, "El parámetro 'idCliente' debe ser un entero positivo", null));
                        return;
                    }
                    List<Vehiculos> listaPorCliente = vehiculoDAO.listarPorCliente(idCliente);
                    enviarJson(response, HttpServletResponse.SC_OK,
                            new ApiResponse(true, "Vehículos del cliente obtenidos correctamente", listaPorCliente));
                } catch (NumberFormatException e) {
                    enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                            new ApiResponse(false, "El parámetro 'idCliente' debe ser numérico", null));
                }
                return;
            }

            List<Vehiculos> lista = vehiculoDAO.listar();
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Lista de vehículos obtenida correctamente", lista));
            return;
        }

        // GET /api/vehiculos/{id}
        Integer id = extraerId(pathInfo);
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El ID del vehículo debe ser un número entero positivo", null));
            return;
        }

        Vehiculos vehiculo = vehiculoDAO.obtenerPorId(id);
        if (vehiculo == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se encontró el vehículo con ID " + id, null));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_OK,
                new ApiResponse(true, "Vehículo encontrado", vehiculo));
    }

    // ==================== POST: Registrar vehículo ====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Vehiculos nuevoVehiculo;
        try {
            nuevoVehiculo = leerBodyJson(request, Vehiculos.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarVehiculo(nuevoVehiculo, 0);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        boolean insertado = vehiculoDAO.insertar(nuevoVehiculo);
        if (insertado) {
            enviarJson(response, HttpServletResponse.SC_CREATED,
                    new ApiResponse(true, "Vehículo registrado exitosamente", nuevoVehiculo));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al guardar el vehículo en la base de datos", null));
        }
    }

    // ==================== PUT: Actualizar vehículo ====================
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/vehiculos/1", null));
            return;
        }

        Vehiculos existente = vehiculoDAO.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede actualizar: el vehículo con ID " + id + " no existe", null));
            return;
        }

        Vehiculos datosActualizados;
        try {
            datosActualizados = leerBodyJson(request, Vehiculos.class);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El formato del JSON enviado es inválido", null));
            return;
        }

        String errorValidacion = validarVehiculo(datosActualizados, id);
        if (errorValidacion != null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, errorValidacion, null));
            return;
        }

        datosActualizados.setIdVehiculo(id);
        boolean actualizado = vehiculoDAO.actualizar(datosActualizados);
        if (actualizado) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Vehículo actualizado exitosamente", datosActualizados));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al actualizar el vehículo en la base de datos", null));
        }
    }

    // ==================== DELETE: Eliminar vehículo ====================
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer id = extraerId(request.getPathInfo());
        if (id == null || id <= 0) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Debe indicar un ID válido en la URL. Ej: /api/vehiculos/1", null));
            return;
        }

        Vehiculos existente = vehiculoDAO.obtenerPorId(id);
        if (existente == null) {
            enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                    new ApiResponse(false, "No se puede eliminar: el vehículo con ID " + id + " no existe", null));
            return;
        }

        boolean eliminado = vehiculoDAO.eliminar(id);
        if (eliminado) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Vehículo eliminado exitosamente", null));
        } else {
            enviarJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    new ApiResponse(false, "Error al eliminar el vehículo en la base de datos", null));
        }
    }

    // ==================== VALIDACIONES Y UTILIDADES ====================
    private String validarVehiculo(Vehiculos v, int idActual) {
        if (v == null) {
            return "El cuerpo de la petición no puede estar vacío.";
        }
        if (estaVacio(v.getPlaca()) || v.getPlaca().trim().length() > 10) {
            return "La 'placa' es obligatoria y debe tener máximo 10 caracteres.";
        }
        if (vehiculoDAO.existePlaca(v.getPlaca(), idActual)) {
            return "Ya existe otro vehículo registrado con la placa '" + v.getPlaca().toUpperCase().trim() + "'.";
        }
        if (estaVacio(v.getMarca()) || v.getMarca().trim().length() > 30) {
            return "La 'marca' es obligatoria y debe tener máximo 30 caracteres.";
        }
        if (estaVacio(v.getModelo()) || v.getModelo().trim().length() > 10) {
            return "El 'modelo' es obligatorio y debe tener máximo 10 caracteres.";
        }
        if (v.getIdCliente() <= 0) {
            return "El campo 'idCliente' es obligatorio y debe ser mayor a 0.";
        }
        if (clienteDAO.obtenerPorId(v.getIdCliente()) == null) {
            return "No existe un cliente registrado con el idCliente " + v.getIdCliente() + ".";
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