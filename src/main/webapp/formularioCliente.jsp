<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nuevo Cliente - Manotas Reparations</title>

    <!-- Framework Front-end: Bootstrap 5.3.3 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Librería de Iconos: Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Estilos corporativos del proyecto -->
    <link rel="stylesheet" href="css/manotas-theme.css">
</head>
<body class="bg-light py-5">

<div class="container" style="max-width: 600px;">
    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
        <!-- Cabecera del formulario -->
        <div class="bg-dark text-white p-4 d-flex align-items-center justify-content-between">
            <div>
                <h2 class="h5 fw-bold mb-1">
                    <i class="bi bi-person-plus-fill text-warning me-2"></i>Registrar Nuevo Cliente
                </h2>
                <small class="text-secondary">Manotas Reparations · Módulo de Clientes</small>
            </div>
            <span class="badge bg-primary px-3 py-2">POST</span>
        </div>

        <!-- Cuerpo del formulario -->
        <div class="card-body p-4 p-md-5 bg-white">
            <form action="ClienteServlet" method="POST" novalidate id="formNuevoCliente">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="nombres" class="form-label fw-semibold small text-secondary">Nombres *</label>
                        <input type="text" class="form-control" id="nombres" name="nombres" placeholder="Ej: Carlos Alberto" required>
                    </div>
                    <div class="col-md-6">
                        <label for="apellidos" class="form-label fw-semibold small text-secondary">Apellidos *</label>
                        <input type="text" class="form-control" id="apellidos" name="apellidos" placeholder="Ej: Gómez Pérez" required>
                    </div>
                    <div class="col-md-6">
                        <label for="telefono" class="form-label fw-semibold small text-secondary">Teléfono *</label>
                        <div class="input-group">
                            <span class="input-group-text bg-light"><i class="bi bi-telephone text-secondary"></i></span>
                            <input type="tel" class="form-control" id="telefono" name="telefono" placeholder="Ej: 3001234567" required>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <label for="correo" class="form-label fw-semibold small text-secondary">Correo Electrónico *</label>
                        <div class="input-group">
                            <span class="input-group-text bg-light"><i class="bi bi-envelope text-secondary"></i></span>
                            <input type="email" class="form-control" id="correo" name="correo" placeholder="cliente@correo.com" required>
                        </div>
                    </div>
                    <div class="col-12">
                        <label for="direccion" class="form-label fw-semibold small text-secondary">Dirección de Residencia *</label>
                        <div class="input-group">
                            <span class="input-group-text bg-light"><i class="bi bi-geo-alt text-secondary"></i></span>
                            <input type="text" class="form-control" id="direccion" name="direccion" placeholder="Ej: Calle 45 # 12 - 34" required>
                        </div>
                    </div>
                </div>

                <div class="d-flex align-items-center justify-content-end gap-2 mt-4 pt-3 border-top">
                    <a href="ClienteServlet?accion=listar" class="btn btn-outline-secondary">
                        <i class="bi bi-x-circle me-1"></i>Cancelar
                    </a>
                    <button type="submit" class="btn btn-primary px-4 shadow-sm">
                        <i class="bi bi-save me-1"></i>Guardar Cliente
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Bootstrap JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    'use strict';
    // Control de sesión
    if (!sessionStorage.getItem('usuarioLogueado')) {
        window.location.replace('login.html');
    }

    // Validación visual antes de enviar el formulario
    document.getElementById('formNuevoCliente').addEventListener('submit', function(e) {
        const inputs = this.querySelectorAll('input[required]');
        for (let i = 0; i < inputs.length; i++) {
            if (!inputs[i].value.trim()) {
                e.preventDefault();
                inputs[i].classList.add('is-invalid');
                inputs[i].focus();
                return;
            } else {
                inputs[i].classList.remove('is-invalid');
            }
        }
    });
</script>
</body>
</html>