package cine.servicio;

import cine.excepciones.NegocioException;

public class ServicioAcceso {
    static final String CONTRASENA_ADMINISTRADOR = "admin";

    public Rol ingresar(Rol rol, String contrasena) throws NegocioException {
        if (rol == null) {
            throw new NegocioException("Elegí cómo querés ingresar.");
        }
        if (rol == Rol.ADMINISTRADOR) {
            if (contrasena == null || contrasena.isEmpty()) {
                throw new NegocioException("Ingresá la contraseña de administrador.");
            }
            if (!CONTRASENA_ADMINISTRADOR.equals(contrasena)) {
                throw new NegocioException("Contraseña incorrecta.");
            }
        }
        return rol;
    }
}
