<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Clientes" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestión de Clientes - Manotas Reparations</title>

    <!-- Framework Front-end: Bootstrap 5.3.3 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Librería de Iconos: Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Estilos corporativos del proyecto -->
    <link rel="stylesheet" href="css/manotas-theme.css">
</head>
<body>

<div class="d-flex flex-column flex-lg-row min-vh-100">
    <!-- Barra lateral de navegación (Sidebar unificado) -->
    <aside class="sidebar-mr text-white d-flex flex-column justify-content-between p-3 pb-5 shadow">
        <div>
            <!-- Marca del taller -->
            <div class="d-flex align-items-center gap-2 px-2 py-3 mb-3 border-bottom border-secondary">
                    <span class="badge bg-warning text-dark p-2 fs-6">
                        <i class="bi bi-tools"></i>
                    </span>
                <div>
                    <div class="fw-bold lh-sm">Manotas</div>
                    <small class="text-info fw-semibold">Reparations</small>
                </div>
            </div>

            <!-- Menú principal -->
            <nav aria-label="Menú principal">
                <ul class="nav flex-column">
                    <li class="nav-item">
                        <a href="dashboard.html" class="nav-link">
                            <i class="bi bi-speedometer2 me-2"></i>Inicio / Dashboard
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="ClienteServlet?accion=listar" class="nav-link active">
                            <i class="bi bi-people-fill me-2"></i>Gestión de Clientes
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="vehiculos.html" class="nav-link">
                            <i class="bi bi-car-front-fill me-2"></i>Gestión de Vehículos
                        </a>
                    </li>
                    <li class="nav-item">
                        <a href="ordenes.html" class="nav-link">
                            <i class="bi bi-wrench-adjustable me-2"></i>Órdenes de Reparación
                        </a>
                    </li>
                </ul>
            </nav>
        </div>

        <!-- Botón de cierre de sesión en la barra lateral -->
        <div class="pt-3 mb-3 border-top border-secondary">
            <button onclick="cerrarSesion()" class="btn btn-outline-danger w-100 text-start shadow-sm py-2">
                <i class="bi bi-box-arrow-left me-2"></i>Cerrar Sesión
            </button>
        </div>
    </aside>

    <!-- Contenido principal -->
    <main class="flex-grow-1 p-4 p-lg-5">
        <!-- Encabezado con acciones -->
        <header class="d-flex flex-column flex-md-row justify-content-between align-items-md-center pb-3 mb-4 border-bottom gap-3">
            <div>
                <h1 class="h3 fw-bold text-dark mb-1">
                    <i class="bi bi-people-fill text-primary me-2"></i>Gestión de Clientes
                </h1>
                <p class="text-muted mb-0">Directorio y base de datos de propietarios del taller automotriz</p>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <a href="dashboard.html" class="btn btn-outline-secondary">
                    <i class="bi bi-arrow-left me-1"></i>Volver al Dashboard
                </a>
                <a href="formularioCliente.jsp" class="btn btn-primary shadow-sm">
                    <i class="bi bi-person-plus-fill me-1"></i>+ Nuevo Cliente
                </a>
            </div>
        </header>

        <!-- Barra de búsqueda rápida en tabla -->
        <div class="card border-0 shadow-sm mb-4">
            <div class="card-body p-3">
                <div class="input-group">
                        <span class="input-group-text bg-light border-end-0">
                            <i class="bi bi-search text-muted"></i>
                        </span>
                    <input type="text" id="filtroClientes" class="form-control border-start-0"
                           placeholder="Filtrar clientes por nombre, teléfono, correo o dirección en tiempo real...">
                </div>
            </div>
        </div>

        <!-- Contenedor de la tabla -->
        <div class="card border-0 shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" id="tablaClientes">
                    <thead class="table-dark">
                    <tr>
                        <th scope="col" class="py-3 ps-4">ID</th>
                        <th scope="col" class="py-3">Nombres y Apellidos</th>
                        <th scope="col" class="py-3">Teléfono</th>
                        <th scope="col" class="py-3">Correo Electrónico</th>
                        <th scope="col" class="py-3">Dirección</th>
                        <th scope="col" class="py-3 text-center pe-4">Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    <%
                        List<Clientes> lista = (List<Clientes>) request.getAttribute("listaClientes");
                        if (lista != null && !lista.isEmpty()) {
                            for (Clientes c : lista) {
                    %>
                    <tr>
                        <td class="ps-4">
                                    <span class="badge text-bg-primary rounded-pill px-3 py-2">
                                        #<%= c.getId_cliente() %>
                                    </span>
                        </td>
                        <td>
                            <div class="fw-bold text-dark"><%= c.getNombres() %> <%= c.getApellidos() %></div>
                            <small class="text-muted">Propietario registrado</small>
                        </td>
                        <td>
                            <i class="bi bi-telephone text-secondary me-1"></i>
                            <%= (c.getTelefono() != null && !c.getTelefono().isEmpty()) ? c.getTelefono() : "<span class='text-muted'>-</span>" %>
                        </td>
                        <td>
                            <i class="bi bi-envelope text-secondary me-1"></i>
                            <%= (c.getCorreo() != null && !c.getCorreo().isEmpty()) ? c.getCorreo() : "<span class='text-muted'>-</span>" %>
                        </td>
                        <td>
                            <i class="bi bi-geo-alt text-secondary me-1"></i>
                            <%= c.getDireccion() %>
                        </td>
                        <td class="text-center pe-4">
                            <a href="ClienteServlet?accion=eliminar&id=<%= c.getId_cliente() %>"
                               class="btn btn-sm btn-outline-danger"
                               onclick="return confirm('¿Seguro que desea eliminar a <%= c.getNombres() %> <%= c.getApellidos() %>?');"
                               title="Eliminar cliente">
                                <i class="bi bi-trash-fill me-1"></i>Eliminar
                            </a>
                        </td>
                    </tr>
                    <%
                        }
                    } else {
                    %>
                    <tr>
                        <td colspan="6" class="text-center py-5 text-muted">
                            <i class="bi bi-inbox fs-1 d-block mb-2 text-secondary"></i>
                            No hay clientes registrados en la base de datos actualmente.
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- Bootstrap JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    /**
     * Control de sesión y filtro dinámico de Clientes
     */
    'use strict';

    if (!sessionStorage.getItem('usuarioLogueado')) {
        window.location.replace('login.html');
    }

    function cerrarSesion() {
        sessionStorage.clear();
        window.location.replace('login.html');
    }

    // Filtro en tiempo real para la tabla de clientes (ciclo for)
    document.getElementById('filtroClientes').addEventListener('input', function(e) {
        const filtro = e.target.value.toLowerCase();
        const filas = document.querySelectorAll('#tablaClientes tbody tr');

        for (let i = 0; i < filas.length; i++) {
            const textoFila = filas[i].textContent.toLowerCase();
            if (textoFila.includes(filtro)) {
                filas[i].style.display = '';
            } else {
                filas[i].style.display = 'none';
            }
        }
    });
</script>

</body>
</html>