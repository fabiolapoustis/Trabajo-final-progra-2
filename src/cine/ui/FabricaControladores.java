package cine.ui;

import cine.servicio.Servicios;
import javafx.util.Callback;

public class FabricaControladores implements Callback<Class<?>, Object> {
    private final Servicios servicios;
    private final Navegador navegador;

    public FabricaControladores(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
    }

    @Override
    public Object call(Class<?> tipo) {
        try {
            try {
                return tipo.getConstructor(Servicios.class, Navegador.class).newInstance(servicios, navegador);
            } catch (NoSuchMethodException e1) {
                try {
                    return tipo.getConstructor(Servicios.class).newInstance(servicios);
                } catch (NoSuchMethodException e2) {
                    try {
                        return tipo.getConstructor(Navegador.class).newInstance(navegador);
                    } catch (NoSuchMethodException e3) {
                        return tipo.getDeclaredConstructor().newInstance();
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo crear el controlador " + tipo.getName(), e);
        }
    }
}
