package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import dao.OrdenServicioDAO;
import dao.TallerDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/taller/*")
public class TallerApiServlet extends HttpServlet {

    private final TallerDAO tallerDAO = new TallerDAO();
    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();
    private final Gson gson = new Gson();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();

    // ==================== GET ====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = limpiarPath(request.getPathInfo());

        // GET /api/taller/catalogos -> empleados, servicios y materiales
        if (path.equals("catalogos")) {
            Map<String, Object> catalogos = new HashMap<>();
            catalogos.put("empleados", tallerDAO.listarEmpleados());
            catalogos.put("servicios", tallerDAO.listarServicios());
            catalogos.put("materiales", tallerDAO.listarMateriales());
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Catálogos del taller obtenidos", catalogos));
            return;
        }

        // GET /api/taller/resumen -> resumen de técnicos y totales por orden
        if (path.equals("resumen")) {
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Resumen de órdenes obtenido", tallerDAO.obtenerResumenPorOrden()));
            return;
        }

        // GET /api/taller/ordenes/{idOrden} -> detalle completo de una orden
        String[] parts = path.split("/");
        if (parts.length == 2 && parts[0].equals("ordenes")) {
            Integer idOrden = parseIntSafe(parts[1]);
            if (idOrden == null || idOrden <= 0) {
                enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        new ApiResponse(false, "ID de orden inválido", null));
                return;
            }
            if (ordenDAO.obtenerPorId(idOrden) == null) {
                enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                        new ApiResponse(false, "Orden #" + idOrden + " no encontrada", null));
                return;
            }

            Map<String, Object> detalle = new HashMap<>();
            detalle.put("tecnicos", tallerDAO.listarTecnicosDeOrden(idOrden));
            detalle.put("servicios", tallerDAO.listarServiciosDeOrden(idOrden));
            detalle.put("materiales", tallerDAO.listarMaterialesDeOrden(idOrden));
            enviarJson(response, HttpServletResponse.SC_OK,
                    new ApiResponse(true, "Detalle de orden obtenido", detalle));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                new ApiResponse(false, "Ruta no encontrada", null));
    }

    // ==================== POST ====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = limpiarPath(request.getPathInfo());
        Map<String, Object> body;
        try {
            body = leerBodyMap(request);
        } catch (JsonSyntaxException e) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "Formato JSON inválido", null));
            return;
        }

        if (body == null) {
            enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    new ApiResponse(false, "El cuerpo de la petición no puede estar vacío", null));
            return;
        }

        // 1. Crear empleado: POST /api/taller/empleados
        if (path.equals("empleados")) {
            String nombre = getString(body, "nombre");
            String cargo = getString(body, "cargo");
            if (nombre == null || nombre.length() > 50 || cargo == null || cargo.length() > 30) {
                enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        new ApiResponse(false, "Nombre (máx 50) y cargo (máx 30) son obligatorios", null));
                return;
            }
            boolean ok = tallerDAO.insertarEmpleado(nombre, cargo);
            enviarJson(response, ok ? 201 : 500,
                    new ApiResponse(ok, ok ? "Técnico registrado" : "Error al registrar técnico", null));
            return;
        }

        // 2. Crear servicio: POST /api/taller/servicios
        if (path.equals("servicios")) {
            String descripcion = getString(body, "descripcion");
            Double precio = getDouble(body, "precio");
            if (descripcion == null || descripcion.length() > 100 || precio == null || precio <= 0) {
                enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        new ApiResponse(false, "Descripción (máx 100) y precio mayor a 0 son obligatorios", null));
                return;
            }
            boolean ok = tallerDAO.insertarServicio(descripcion, precio);
            enviarJson(response, ok ? 201 : 500,
                    new ApiResponse(ok, ok ? "Servicio registrado" : "Error al registrar servicio", null));
            return;
        }

        // 3. Crear material/repuesto: POST /api/taller/materiales
        if (path.equals("materiales")) {
            String nombre = getString(body, "nombre");
            String unidad = getString(body, "unidad");
            Double precioUnitario = getDouble(body, "precioUnitario");
            if (nombre == null || nombre.length() > 50 || unidad == null || unidad.length() > 10
                    || precioUnitario == null || precioUnitario <= 0) {
                enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        new ApiResponse(false, "Nombre, unidad (máx 10) y precio unitario > 0 son obligatorios", null));
                return;
            }
            boolean ok = tallerDAO.insertarMaterial(nombre, unidad, precioUnitario);
            enviarJson(response, ok ? 201 : 500,
                    new ApiResponse(ok, ok ? "Material registrado" : "Error al registrar material", null));
            return;
        }

        // 4. Asignaciones sobre una orden: /api/taller/ordenes/{idOrden}/{tecnicos|servicios|materiales}
        String[] parts = path.split("/");
        if (parts.length == 3 && parts[0].equals("ordenes")) {
            Integer idOrden = parseIntSafe(parts[1]);
            if (idOrden == null || idOrden <= 0 || ordenDAO.obtenerPorId(idOrden) == null) {
                enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                        new ApiResponse(false, "La orden de servicio indicada no existe", null));
                return;
            }

            if (parts[2].equals("tecnicos")) {
                Integer idEmpleado = getInt(body, "idEmpleado");
                if (idEmpleado == null || idEmpleado <= 0) {
                    enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                            new ApiResponse(false, "Debe seleccionar un técnico válido", null));
                    return;
                }
                String error = tallerDAO.asignarTecnico(idOrden, idEmpleado);
                enviarJson(response, error == null ? 201 : 400,
                        new ApiResponse(error == null, error == null ? "Técnico asignado" : error, null));
                return;
            }

            if (parts[2].equals("servicios")) {
                Integer idServicio = getInt(body, "idServicio");
                Integer cantidad = getInt(body, "cantidad");
                if (idServicio == null || idServicio <= 0 || cantidad == null || cantidad <= 0) {
                    enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                            new ApiResponse(false, "Servicio y cantidad mayor a 0 son obligatorios", null));
                    return;
                }
                boolean ok = tallerDAO.agregarServicioOrden(idOrden, idServicio, cantidad);
                enviarJson(response, ok ? 201 : 400,
                        new ApiResponse(ok, ok ? "Servicio agregado a la orden" : "No se pudo agregar el servicio", null));
                return;
            }

            if (parts[2].equals("materiales")) {
                Integer idMaterial = getInt(body, "idMaterial");
                Double cantidad = getDouble(body, "cantidad");
                if (idMaterial == null || idMaterial <= 0 || cantidad == null || cantidad <= 0) {
                    enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                            new ApiResponse(false, "Material/repuesto y cantidad mayor a 0 son obligatorios", null));
                    return;
                }
                boolean ok = tallerDAO.agregarMaterialOrden(idOrden, idMaterial, cantidad);
                enviarJson(response, ok ? 201 : 400,
                        new ApiResponse(ok, ok ? "Repuesto/material agregado a la orden" : "No se pudo agregar el material", null));
                return;
            }
        }

        enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                new ApiResponse(false, "Ruta POST no encontrada", null));
    }

    // ==================== DELETE ====================
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = limpiarPath(request.getPathInfo());
        String[] parts = path.split("/");
        if (parts.length == 2) {
            Integer id = parseIntSafe(parts[1]);
            if (id == null || id <= 0) {
                enviarJson(response, HttpServletResponse.SC_BAD_REQUEST,
                        new ApiResponse(false, "ID inválido", null));
                return;
            }
            boolean ok = false;
            if (parts[0].equals("tecnicos")) ok = tallerDAO.quitarTecnico(id);
            else if (parts[0].equals("servicios")) ok = tallerDAO.quitarServicioOrden(id);
            else if (parts[0].equals("materiales")) ok = tallerDAO.quitarMaterialOrden(id);

            enviarJson(response, ok ? 200 : 404,
                    new ApiResponse(ok, ok ? "Registro eliminado" : "Registro no encontrado", null));
            return;
        }

        enviarJson(response, HttpServletResponse.SC_NOT_FOUND,
                new ApiResponse(false, "Ruta DELETE no encontrada", null));
    }

    // ==================== UTILIDADES ====================
    private String limpiarPath(String pathInfo) {
        if (pathInfo == null) return "";
        return pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
    }

    private Integer parseIntSafe(String val) {
        try { return Integer.parseInt(val.trim()); } catch (Exception e) { return null; }
    }

    private String getString(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        String s = v.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private Integer getInt(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        try {
            if (v instanceof Number) return ((Number) v).intValue();
            return Integer.parseInt(v.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Double getDouble(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        try {
            if (v instanceof Number) return ((Number) v).doubleValue();
            return Double.parseDouble(v.toString().trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> leerBodyMap(HttpServletRequest request) throws IOException {
        request.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
        }
        if (sb.toString().trim().isEmpty()) return null;
        return gson.fromJson(sb.toString(), MAP_TYPE);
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