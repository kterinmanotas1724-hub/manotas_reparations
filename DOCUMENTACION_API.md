# Documentación Técnica de Servicios Web (API REST)
**Proyecto Formativo:** Manotas Reparations — Sistema de Gestión para Taller de Latonería, Pintura y Soldadura  
**Programa:** Análisis y Desarrollo de Software (ADSO) — SENA  
**Evidencia:** GA7-220501096-AA5-EV03 — Diseño y desarrollo de servicios web  
**Autor:** Aristides Enrique Manotas Hinojosa

---

## 1. Información General y Tecnologías
* **Lenguaje:** Java 17 (Maven)
* **Servidor de Aplicaciones:** Apache Tomcat 10 (Jakarta Servlet 5.0)
* **Serialización JSON:** Google Gson 2.10.1
* **Base de Datos:** MySQL / MariaDB (`manotas_reparations`)
* **URL Base Local:** `http://localhost:8082/manotas_reparations`
* **Content-Type:** `application/json; charset=UTF-8`

### Formato Estándar de Respuesta (`ApiResponse`)
Todos los endpoints responden con la siguiente estructura JSON:
```json
{
  "ok": true,
  "mensaje": "Descripción del resultado de la operación",
  "data": {}
}
```

### Códigos de Estado HTTP Utilizados
| Código | Significado | Uso en la API |
| :--- | :--- | :--- |
| `200 OK` | Petición exitosa | Consultas (`GET`), actualizaciones (`PUT`), eliminaciones (`DELETE`) y login exitoso |
| `201 Created` | Recurso creado | Creación exitosa de clientes y órdenes de servicio (`POST`) |
| `400 Bad Request` | Error de validación | Campos obligatorios vacíos, JSON inválido, correo/teléfono inválido, placa duplicada o estado no permitido |
| `401 Unauthorized` | No autorizado | Usuario o contraseña incorrectos en el login |
| `404 Not Found` | Recurso no encontrado | Cuando el ID consultado, editado o eliminado no existe en la base de datos |
| `500 Internal Server Error` | Error de servidor | Error inesperado de conexión o SQL |

> **[Insertar aquí Captura 1: `01_Estructura_API_y_Tomcat_Activo.png`]**

---

## 2. Módulo de Autenticación (`/api/auth/login`)

### 2.1. Iniciar Sesión
* **Método:** `POST`
* **Endpoint:** `/api/auth/login`
* **Descripción:** Verifica las credenciales del usuario contra la tabla `usuarios` y retorna sus datos básicos y rol (sin exponer la contraseña).
* **Validaciones:**
    * El cuerpo JSON no puede estar vacío ni mal formado (`400`).
    * Los campos `usuario` y `contrasena` son obligatorios (`400`).
    * Si las credenciales no coinciden retorna `401 Unauthorized`.

**Ejemplo de Request:**
```json
{
  "usuario": "amanotash",
  "contrasena": "1067"
}
```

**Ejemplo de Response Exitosa (`200 OK`):**
```json
{
  "ok": true,
  "mensaje": "Inicio de sesión exitoso",
  "data": {
    "usuario": "amanotash",
    "id": 1,
    "nombreCompleto": "Aristides Enrique Manotas Hinojosa",
    "rol": "Administrador"
  }
}
```
> **[Insertar aquí Captura 13: `13_POST_Login_Exitoso_200.png`]**

**Ejemplo de Response de Error (`401 Unauthorized`):**
```json
{
  "ok": false,
  "mensaje": "Usuario o contraseña incorrectos"
}
```
> **[Insertar aquí Captura 14: `14_POST_Login_Credenciales_Invalidas_401.png`]**

---

## 3. Módulo de Clientes (`/api/clientes`)

### 3.1. Listar todos los clientes
* **Método:** `GET`
* **Endpoint:** `/api/clientes`
* **Descripción:** Obtiene el listado completo de clientes registrados en el taller ordenados de forma descendente por ID.
* **Response Exitosa (`200 OK`):**
```json
{
  "ok": true,
  "mensaje": "Lista de clientes obtenida correctamente",
  "data": [
    {
      "id_cliente": 22,
      "nombres": "ARISTIDES ENRIQUE",
      "apellidos": "MANOTAS HINOJOSA",
      "telefono": "3113500332",
      "correo": "kterinmanotas1724@hotmail.com",
      "direccion": "CR 16 CLL 3 CASA 64"
    }
  ]
}
```
> **[Insertar aquí Captura 2: `02_GET_Listar_Clientes_200.png`]**

### 3.2. Obtener un cliente por ID
* **Método:** `GET`
* **Endpoint:** `/api/clientes/{id}`
* **Validaciones:** El `id` debe ser entero positivo (`400`). Si no existe en la base de datos responde `404 Not Found`.

**Ejemplo de Error (`404 Not Found` para ID `999`):**
```json
{
  "ok": false,
  "mensaje": "No se encontró el cliente con ID 999"
}
```
> **[Insertar aquí Captura 5: `05_GET_Cliente_No_Encontrado_404.png`]**

### 3.3. Registrar nuevo cliente
* **Método:** `POST`
* **Endpoint:** `/api/clientes`
* **Validaciones:**
    * `nombres`: obligatorio, máximo 50 caracteres.
    * `apellidos`: obligatorio, máximo 100 caracteres.
    * `direccion`: obligatorio, máximo 50 caracteres.
    * `telefono`: si se envía, debe ser numérico de 7 a 15 dígitos.
    * `correo`: si se envía, debe tener formato de email válido y máximo 100 caracteres.

**Request Válida:**
```json
{
  "nombres": "Carlos Alberto",
  "apellidos": "Mendoza Ruiz",
  "telefono": "3109876543",
  "correo": "carlos.mendoza@correo.com",
  "direccion": "Calle 45 # 12-30"
}
```

**Response Exitosa (`201 Created`):**
```json
{
  "ok": true,
  "mensaje": "Cliente registrado exitosamente",
  "data": {
    "id_cliente": 0,
    "nombres": "Carlos Alberto",
    "apellidos": "Mendoza Ruiz",
    "telefono": "3109876543",
    "correo": "carlos.mendoza@correo.com",
    "direccion": "Calle 45 # 12-30"
  }
}
```
> **[Insertar aquí Captura 3: `03_POST_Crear_Cliente_201.png`]**

**Response de Validación Fallida (`400 Bad Request`):**
```json
{
  "ok": false,
  "mensaje": "El campo 'nombres' es obligatorio y máximo de 50 caracteres."
}
```
> **[Insertar aquí Captura 4: `04_POST_Validacion_Cliente_Error_400.png`]**

### 3.4. Actualizar cliente
* **Método:** `PUT`
* **Endpoint:** `/api/clientes/{id}`
* **Descripción:** Actualiza los datos de un cliente existente verificando primero que el ID exista (`404` si no existe) y aplicando todas las validaciones de campos (`400`).

**Response Exitosa (`200 OK` para ID `23`):**
```json
{
  "ok": true,
  "mensaje": "Cliente actualizado exitosamente",
  "data": {
    "id_cliente": 23,
    "nombres": "Carlos Alberto",
    "apellidos": "Mendoza Ruiz",
    "telefono": "3150001122",
    "correo": "carlos.actualizado@correo.com",
    "direccion": "Av Principal # 80-10"
  }
}
```
> **[Insertar aquí Captura 6: `06_PUT_Actualizar_Cliente_200.png`]**

### 3.5. Eliminar cliente
* **Método:** `DELETE`
* **Endpoint:** `/api/clientes/{id}`
* **Descripción:** Elimina un cliente por ID verificando previamente su existencia.

**Response Exitosa (`200 OK` para ID `23`):**
```json
{
  "ok": true,
  "mensaje": "Cliente eliminado exitosamente"
}
```
> **[Insertar aquí Captura 7: `07_DELETE_Eliminar_Cliente_200.png`]**

---

## 4. Módulo de Vehículos (`/api/vehiculos`)

### 4.1. Listar vehículos (y filtro opcional por cliente)
* **Método:** `GET`
* **Endpoints:**
    * `/api/vehiculos` (Lista todos los vehículos)
    * `/api/vehiculos?idCliente={id}` (Lista los vehículos de un cliente específico)
    * `/api/vehiculos/{id}` (Obtiene un vehículo por su ID)

**Response Exitosa (`200 OK`):**
```json
{
  "ok": true,
  "mensaje": "Lista de vehículos obtenida correctamente",
  "data": [
    {
      "idVehiculo": 2,
      "placa": "GNR-76D",
      "marca": "PULSAR",
      "modelo": "2014",
      "idCliente": 2
    }
  ]
}
```
> **[Insertar aquí Captura 8: `08_GET_Listar_Vehiculos_200.png`]**

### 4.2. Registrar, Actualizar y Eliminar Vehículo
* **Métodos:** `POST /api/vehiculos`, `PUT /api/vehiculos/{id}`, `DELETE /api/vehiculos/{id}`
* **Validaciones:**
    * `placa`: obligatoria, máximo 10 caracteres, **no puede repetirse** en otro vehículo registrado.
    * `marca`: obligatoria, máximo 30 caracteres.
    * `modelo`: obligatorio, máximo 10 caracteres.
    * `idCliente`: obligatorio y **debe existir** en la tabla `clientes`.

**Response de Validación de Placa Duplicada (`400 Bad Request`):**
```json
{
  "ok": false,
  "mensaje": "Ya existe otro vehículo registrado con la placa 'GNR-76D'."
}
```
> **[Insertar aquí Captura 9: `09_POST_Validacion_Placa_Duplicada_400.png`]**

---

## 5. Módulo de Órdenes de Servicio (`/api/ordenes`)

### 5.1. Listar y filtrar órdenes por estado
* **Método:** `GET`
* **Endpoints:**
    * `/api/ordenes` (Todas las órdenes)
    * `/api/ordenes?estado={estado}` (Filtra por etapa del taller)
    * `/api/ordenes/{id}` (Consulta una orden específica)

### 5.2. Crear orden de servicio
* **Método:** `POST`
* **Endpoint:** `/api/ordenes`
* **Validaciones de Negocio:**
    * `fechaIngreso`: obligatoria en formato `YYYY-MM-DD`.
    * `estado`: obligatorio. Solo permite: `Recibido`, `En latoneria`, `En soldadura`, `En pintura`, `Terminado`, `Entregado`.
    * `idCliente` e `idVehiculo`: ambos deben existir en MySQL y **el vehículo debe pertenecer al cliente indicado**.

**Request Válida:**
```json
{
  "fechaIngreso": "2026-11-30",
  "estado": "En pintura",
  "idCliente": 2,
  "idVehiculo": 2
}
```

**Response Exitosa (`201 Created`):**
```json
{
  "ok": true,
  "mensaje": "Orden de servicio creada exitosamente",
  "data": {
    "idOrden": 0,
    "fechaIngreso": "2026-11-30",
    "estado": "En pintura",
    "idCliente": 2,
    "idVehiculo": 2
  }
}
```
> **[Insertar aquí Captura 10: `10_POST_Crear_Orden_Servicio_201.png`]**

**Response de Estado Inválido (`400 Bad Request`):**
```json
{
  "ok": false,
  "mensaje": "Estado inválido. Valores permitidos: Recibido, En latoneria, En soldadura, En pintura, Terminado, Entregado"
}
```
> **[Insertar aquí Captura 12: `12_POST_Validacion_Estado_Orden_Invalido_400.png`]**

### 5.3. Actualizar orden / Cambiar etapa del taller
* **Método:** `PUT`
* **Endpoint:** `/api/ordenes/{id}`
* **Descripción:** Permite actualizar el estado del vehículo dentro del taller (ej. de `"En pintura"` a `"Terminado"`).

**Response Exitosa (`200 OK` para ID `1`):**
```json
{
  "ok": true,
  "mensaje": "Orden de servicio actualizada exitosamente",
  "data": {
    "idOrden": 1,
    "fechaIngreso": "2026-11-30",
    "estado": "Terminado",
    "idCliente": 2,
    "idVehiculo": 2
  }
}
```
> **[Insertar aquí Captura 11: `11_PUT_Actualizar_Estado_Orden_200.png`]**

### 5.4. Eliminar orden de servicio
* **Método:** `DELETE`
* **Endpoint:** `/api/ordenes/{id}`

---

## 6. Control de Versiones (Git y GitHub)
El proyecto fue gestionado mediante **Git** con ramas y commits descriptivos, sincronizado en repositorio remoto en GitHub.

> **[Insertar aquí Captura 15: `15_Repositorio_GitHub_Commits.png`]**