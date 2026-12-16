package cl.duoc.MovilDesviaciones.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Fechas {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private Fechas() {
    }

    public static String ahora() {
        return LocalDateTime.now().format(FORMATO);
    }

    public static String haceHoras(int horas) {
        return LocalDateTime.now().minusHours(horas).format(FORMATO);
    }
}
