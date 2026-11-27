package cine.persistencia;

import cine.excepciones.PersistenciaException;
import cine.modelo.Formatos;
import cine.modelo.Reserva;
import cine.modelo.TipoEntrada;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ExportadorCsv {
    public static final String SEPARADOR = ";";

    public static final String[] ENCABEZADOS = {
        "codigo", "estado", "fecha_reserva", "dni_cliente", "nombre_cliente",
        "pelicula", "sala", "fecha_funcion", "hora_funcion", "butacas",
        "cant_general", "cant_estudiante", "importe_total", "fecha_cancelacion"
    };

    public void exportar(List<Reserva> reservas, Path destino) throws PersistenciaException {
        try {
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            try (BufferedWriter w = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
                w.write('﻿');
                w.write(String.join(SEPARADOR, ENCABEZADOS));
                w.newLine();
                for (Reserva r : reservas) {
                    w.write(linea(r));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo exportar a " + destino + ": " + e.getMessage(), e);
        }
    }

    private String linea(Reserva r) {
        String[] campos = {
            r.getCodigo(),
            r.getEstado().toString(),
            Formatos.FECHA_HORA.format(r.getFechaHoraReserva()),
            r.getCliente().getDni(),
            r.getCliente().getNombre(),
            r.getFuncion().getPelicula().getTitulo(),
            r.getFuncion().getSala().getNombre(),
            Formatos.FECHA.format(r.getFuncion().getInicio()),
            Formatos.HORA.format(r.getFuncion().getInicio()),
            r.getCodigosButacas(),
            String.valueOf(r.contarEntradas(TipoEntrada.GENERAL)),
            String.valueOf(r.contarEntradas(TipoEntrada.ESTUDIANTE)),
            r.getImporteTotal().toPlainString().replace('.', ','),
            r.getFechaHoraCancelacion() == null ? "" : Formatos.FECHA_HORA.format(r.getFechaHoraCancelacion())
        };
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    static String escapar(String campo) {
        if (campo == null) {
            return "";
        }
        if (campo.contains(SEPARADOR) || campo.contains("\"") || campo.contains("\n") || campo.contains("\r")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }
}
