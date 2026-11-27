package cine.modelo;

import java.io.Serializable;
import java.util.Objects;

public final class Butaca implements Serializable, Comparable<Butaca> {
    private static final long serialVersionUID = 1L;

    private final int salaId;
    private final int fila;
    private final int numero;

    Butaca(int salaId, int fila, int numero) {
        this.salaId = salaId;
        this.fila = fila;
        this.numero = numero;
    }

    public static String letraDeFila(int fila) {
        return String.valueOf((char) ('A' + fila - 1));
    }

    public int getSalaId() {
        return salaId;
    }

    public int getFila() {
        return fila;
    }

    public String getLetraFila() {
        return letraDeFila(fila);
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigo() {
        return getLetraFila() + numero;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Butaca b
                && salaId == b.salaId && fila == b.fila && numero == b.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(salaId, fila, numero);
    }

    @Override
    public int compareTo(Butaca o) {
        if (fila != o.fila) {
            return Integer.compare(fila, o.fila);
        }
        return Integer.compare(numero, o.numero);
    }

    @Override
    public String toString() {
        return getCodigo();
    }
}
