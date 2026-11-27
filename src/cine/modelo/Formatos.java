package cine.modelo;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatos {
    public static final Locale LOCALE = Locale.of("es", "AR");
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DIA_CORTO = DateTimeFormatter.ofPattern("EEE dd/MM", LOCALE);
    public static final DateTimeFormatter DIA_FECHA = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy", LOCALE);

    private Formatos() {
    }

    public static String moneda(BigDecimal importe) {
        NumberFormat nf = NumberFormat.getNumberInstance(LOCALE);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "$ " + nf.format(importe);
    }
}
