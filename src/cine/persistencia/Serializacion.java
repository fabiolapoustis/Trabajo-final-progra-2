package cine.persistencia;

import cine.excepciones.PersistenciaException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public final class Serializacion {
    private Serializacion() {
    }

    public static byte[] aBytes(EstadoCine estado) throws PersistenciaException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(estado);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo serializar el estado del cine: " + e.getMessage(), e);
        }
        return bytes.toByteArray();
    }

    public static EstadoCine desdeBytes(byte[] datos) throws PersistenciaException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(datos))) {
            Object leido = in.readObject();
            if (!(leido instanceof EstadoCine estado)) {
                throw new PersistenciaException("El contenido no corresponde a datos del cine.");
            }
            return estado;
        } catch (InvalidClassException e) {
            throw new PersistenciaException("Los datos fueron guardados con una versión incompatible del programa.", e);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("Los datos están dañados o no se pueden interpretar: " + e.getMessage(), e);
        }
    }
}
