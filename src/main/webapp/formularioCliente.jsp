<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Nuevo Cliente - Manotas Reparations</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f4f6f9; margin: 40px; }
        .card { max-width: 450px; margin: auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
        h3 { color: #003366; margin-top: 0; }
        label { display: block; margin-top: 12px; font-weight: bold; color: #495057; }
        input[type="text"], input[type="email"] { width: 100%; padding: 8px; margin-top: 4px; box-sizing: border-box; border: 1px solid #ced4da; border-radius: 4px; }
        .botones { margin-top: 20px; }
        .btn-save { background-color: #007bff; color: white; border: none; padding: 10px 16px; border-radius: 4px; cursor: pointer; font-size: 15px; }
        .btn-cancel { text-decoration: none; color: #6c757d; margin-left: 15px; }
    </style>
</head>
<body>
<div class="card">
    <h3>Registrar Nuevo Cliente</h3>

    <!-- FORMULARIO HTML CON MÉTODO POST -->
    <form action="ClienteServlet" method="POST">
        <label>Nombres:</label>
        <input type="text" name="nombres" required>

        <label>Apellidos:</label>
        <input type="text" name="apellidos" required>

        <label>Teléfono:</label>
        <input type="text" name="telefono" required>

        <label>Correo Electrónico:</label>
        <input type="email" name="correo" required>

        <label>Dirección:</label>
        <input type="text" name="direccion" required>

        <div class="botones">
            <button type="submit" class="btn-save">Guardar Cliente</button>
            <a href="ClienteServlet?accion=listar" class="btn-cancel">Cancelar</a>
        </div>
    </form>
</div>
</body>
</html>