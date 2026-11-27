package cine.persistencia;

import cine.excepciones.PersistenciaException;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class AlmacenArchivoSerializado implements AlmacenEstado {
    public static final String PROPIEDAD_CARPETA = "cine.datos";
    public static final String NOMBRE_ARCHIVO = "cine.dat";

    private final Path archivo;

    public AlmacenArchivoSerializado(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    public static Path carpetaPorDefecto() {
        String configurada = System.getProperty(PROPIEDAD_CARPETA);
        if (configurada != null && !configurada.isBlank()) {
            return Path.of(configurada).toAbsolutePath();
        }
        return Path.of(System.getProperty("user.dir"), "datos").toAbsolutePath();
    }

    public static AlmacenArchivoSerializado porDefecto() {
        return new AlmacenArchivoSerializado(carpetaPorDefecto().resolve(NOMBRE_ARCHIVO));
    }


    @Override
    public boolean existe() {
        return Files.exists(archivo);
    }

    @Override
    public EstadoCine cargar() throws PersistenciaException {
        if (!Files.isRegularFile(archivo)) {
            throw new PersistenciaException("No existe el archivo de datos " + archivo + ".");
        }
        try {
            return Serializacion.desdeBytes(Files.readAllBytes(archivo));
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo + ": " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            throw new PersistenciaException("No se pudo recuperar " + archivo + ". " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(EstadoCine estado) throws PersistenciaException {
        byte[] datos = Serializacion.aBytes(estado);
        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try {
            Files.createDirectories(archivo.getParent());
            Files.write(temporal, datos);
            try {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException ignorada) {
            }
            throw new PersistenciaException("No se pudo guardar en " + archivo + ": " + e.getMessage()
                    + ". Los datos anteriores del archivo no se modificaron.", e);
        }
    }


    @Override
    public String descripcion() {
        return archivo.toString();
    }
}
