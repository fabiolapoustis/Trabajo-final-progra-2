package cine.servicio;

public enum Rol {
    USUARIO("Usuario"),
    ADMINISTRADOR("Administrador");

    private final String descripcion;

    Rol(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
