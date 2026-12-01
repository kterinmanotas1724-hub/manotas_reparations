<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Clientes" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Manotas Reparations - Listado de Clientes</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background-color: #f4f6f9; }
        .card { max-width: 950px; margin: auto; background: white; padding: 25px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
        h2 { color: #003366; }
        .btn { padding: 8px 12px; text-decoration: none; border-radius: 4px; font-weight: bold; display: inline-block; }
        .btn-add { background-color: #28a745; color: white; margin-bottom: 15px; }
        .btn-edit { background-color: #ffc107; color: #212529; }
        .btn-del { background-color: #dc3545; color: white; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { border: 1px solid #dee2e6; padding: 10px; text-align: left; }
        th { background-color: #003366; color: white; }
        tr:hover { background-color: #f8f9fa; }
    </style>
</head>
<body>
<div class="card">
    <h2>Sistema Manotas Reparations: Gestión de Clientes</h2>
    <a href="ClienteServlet?accion=nuevo" class="btn btn-add">+ Registrar Nuevo Cliente</a>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Nombres</th>
            <th>Apellidos</th>
            <th>Teléfono</th>
            <th>Correo</th>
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
            <td><%= c.getId_cliente() %></td>
            <td><%= c.getNombres() %></td>
            <td><%= c.getApellidos() %></td>
            <td><%= c.getTelefono() %></td>
            <td><%= c.getCorreo() %></td>
            <td><%= c.getDireccion() %></td>
            <td>
                <a href="ClienteServlet?accion=eliminar&id=<%= c.getId_cliente() %>" class="btn btn-del" onclick="return confirm('¿Seguro que desea eliminar a este cliente?');">Eliminar</a>
            </td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="7" style="text-align: center;">No hay clientes registrados en la base de datos.</td>
        </tr>
        <% } %>
        </tbody>
    </table>
</div>
</body>
</html>