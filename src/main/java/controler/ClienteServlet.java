package controler;

import dao.ClienteDAO;
import model.Clientes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/ClienteServlet")
public class ClienteServlet extends HttpServlet {

    private ClienteDAO dao = new ClienteDAO();

    // MÉTODO GET: Recibe peticiones para listar, editar y eliminar
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "listar":
                List<Clientes> lista = dao.listar();
                request.setAttribute("listaClientes", lista);
                request.getRequestDispatcher("clientes.jsp").forward(request, response);
                break;

            case "nuevo":
                request.getRequestDispatcher("formularioCliente.jsp").forward(request, response);
                break;

            case "editar":
                int idEditar = Integer.parseInt(request.getParameter("id"));
                // Busca por id si tienes el método, o envía a editar
                request.getRequestDispatcher("formularioCliente.jsp").forward(request, response);
                break;

            case "eliminar":
                int idEliminar = Integer.parseInt(request.getParameter("id"));
                dao.eliminar(idEliminar);
                response.sendRedirect("ClienteServlet?accion=listar");
                break;
        }
    }

    // MÉTODO POST: Recibe datos enviados desde los formularios HTML
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String idStr = request.getParameter("id_cliente");
        String nombres = request.getParameter("nombres");
        String apellidos = request.getParameter("apellidos");
        String telefono = request.getParameter("telefono");
        String correo = request.getParameter("correo");
        String direccion = request.getParameter("direccion");

        Clientes c = new Clientes();
        c.setNombres(nombres);
        c.setApellidos(apellidos);
        c.setTelefono(telefono);
        c.setCorreo(correo);
        c.setDireccion(direccion);

        if (idStr == null || idStr.trim().isEmpty()) {
            dao.insertar(c);
        } else {
            c.setId_cliente(Integer.parseInt(idStr));
            dao.actualizar(c);
        }

        response.sendRedirect("ClienteServlet?accion=listar");
    }
}