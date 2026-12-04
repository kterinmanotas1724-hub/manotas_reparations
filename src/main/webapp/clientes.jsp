<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Clientes" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de Clientes - Manotas Reparations</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #f3f4f6; display: flex; height: 100vh; }

        /* Barra lateral profesional idéntica a Vehículos */
        .sidebar { width: 260px; background-color: #1f2937; color: white; display: flex; flex-direction: column; justify-content: space-between; padding: 20px; flex-shrink: 0; }
        .sidebar-header h2 { font-size: 20px; margin-bottom: 30px; color: #60a5fa; }
        .sidebar-menu { list-style: none; flex-grow: 1; }
        .sidebar-menu li { margin-bottom: 15px; }
        .sidebar-menu a { color: #d1d5db; text-decoration: none; font-size: 16px; display: block; padding: 10px 15px; border-radius: 6px; transition: 0.3s; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #374151; color: white; }
        .sidebar-footer a { color: #ef4444; text-decoration: none; font-weight: 600; display: block; padding: 10px 15px; border-radius: 6px; cursor: pointer; transition: 0.3s; }
        .sidebar-footer a:hover { background-color: rgba(239, 68, 68, 0.1); }

        /* Contenido principal */
        .main-content { flex-grow: 1; padding: 40px; overflow-y: auto; }
        .header-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px; }
        .header-top h1 { color: #1f2937; font-size: 26px; }
        .header-top p { color: #6b7280; font-size: 14px; margin-top: 4px; }
        .header-actions { display: flex; gap: 10px; }

        /* Botones estilo Dashboard */
        .btn { padding: 10px 18px; border-radius: 6px; font-weight: 600; text-decoration: none; border: none; cursor: pointer; display: inline-flex; align-items: center; gap: 6px; font-size: 14px; transition: 0.2s; }
        .btn-primary { background-color: #2563eb; color: white; }
        .btn-primary:hover { background-color: #1d4ed8; }
        .btn-back { background-color: #e5e7eb; color: #374151; }
        .btn-back:hover { background-color: #d1d5db; }
        .btn-action-del { background-color: #dc2626; color: white; padding: 6px 12px; font-size: 13px; border-radius: 4px; text-decoration: none; font-weight: 600; display: inline-block; }
        .btn-action-del:hover { background-color: #b91c1c; }
        .btn-action-edit { background-color: #f59e0b; color: white; padding: 6px 12px; font-size: 13px; border-radius: 4px; text-decoration: none; font-weight: 600; display: inline-block; margin-right: 5px; }
        .btn-action-edit:hover { background-color: #d97706; }

        /* Tarjeta y Tabla moderna */
        .table-container { background: white; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); overflow: hidden; }
        table { width: 100%; border-collapse: collapse; text-align: left; }
        th { background-color: #1e3a8a; color: white; padding: 14px 18px; font-size: 14px; font-weight: 600; }
        td { padding: 14px 18px; border-bottom: 1px solid #e5e7eb; color: #374151; font-size: 14px; }
        tr:hover { background-color: #f9fafb; }

        .badge-id { background: #e0e7ff; color: #3730a3; padding: 3px 8px; border-radius: 4px; font-weight: bold; }
        .contact-info { display: flex; flex-direction: column; gap: 2px; }
        .contact-tel { font-weight: 600; color: #1f2937; }
        .contact-email { color: #6b7280; font-size: 13px; }
    </style>
</head>
<body>

<!-- Menú lateral unificado -->
<div class="sidebar">
    <div class="sidebar-header">
        <h2>🛠️ Manotas</h2>
        <ul class="sidebar-menu">
            <li><a href="dashboard.html">🏠 Inicio / Dashboard</a></li>
            <li><a href="ClienteServlet?accion=listar" class="active">👥 Gestión de Clientes</a></li>
            <li><a href="vehiculos.html">🚗 Gestión de Vehículos</a></li>
            <li><a href="ordenes.html">🔧 Órdenes de Reparación</a></li>
        </ul>
    </div>
    <div class="sidebar-footer">
        <a onclick="cerrarSesion()">🚪 Cerrar Sesión</a>
    </div>
</div>

<!-- Contenido Principal -->
<div class="main-content">
    <div class="header-top">
        <div>
            <h1>👥 Gestión de Clientes</h1>
            <p>Directorio y base de datos de propietarios del taller automotriz</p>
        </div>
        <div class="header-actions">
            <a href="dashboard.html" class="btn btn-back">⬅ Volver al Dashboard</a>
            <a href="formularioCliente.jsp" class="btn btn-primary">+ Nuevo Cliente</a>
        </div>
    </div>

    <div class="table-container">
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Nombres y Apellidos</th>
                <th>Teléfono</th>
                <th>Correo Electrónico</th>
                <th>Dirección</th>
                <th>Acciones</th>
            </tr>
            </thead>
            <tbody>
            <%
                List<Clientes> lista = (List<Clientes>) request.getAttribute("listaClientes");
                if (lista != null && !lista.isEmpty()) {
                    for (Clientes c : lista) {
            %>
            <tr>
                <td><span class="badge-id">#<%= c.getId_cliente() %></span></td>
                <td><strong style="color: #111827;"><%= c.getNombres() %> <%= c.getApellidos() %></strong></td>
                <td><%= (c.getTelefono() != null && !c.getTelefono().isEmpty()) ? c.getTelefono() : "<span style='color:#9ca3af;'>-</span>" %></td>
                <td><%= (c.getCorreo() != null && !c.getCorreo().isEmpty()) ? c.getCorreo() : "<span style='color:#9ca3af;'>-</span>" %></td>
                <td><%= c.getDireccion() %></td>
                <td>
                    <a href="ClienteServlet?accion=eliminar&id=<%= c.getId_cliente() %>"
                       class="btn-action-del"
                       onclick="return confirm('¿Seguro que desea eliminar a <%= c.getNombres() %>?');">
                        Eliminar
                    </a>
                </td>
            </tr>
            <%
                }
            } else {
            %>
            <tr>
                <td colspan="6" style="text-align: center; padding: 30px; color: #6b7280;">
                    No hay clientes registrados en la base de datos actualmente.
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<script>
    // Control de sesión
    if (!sessionStorage.getItem('usuarioLogueado')) {
        window.location.replace('login.html');
    }

    function cerrarSesion() {
        sessionStorage.clear();
        window.location.replace('login.html');
    }
</script>

</body>
</html>