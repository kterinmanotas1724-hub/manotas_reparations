package api;

public class ApiResponse {
    private boolean ok;
    private String mensaje;
    private Object data;

    public ApiResponse(boolean ok, String mensaje, Object data) {
        this.ok = ok;
        this.mensaje = mensaje;
        this.data = data;
    }

    public boolean isOk() {
        return ok;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Object getData() {
        return data;
    }
}