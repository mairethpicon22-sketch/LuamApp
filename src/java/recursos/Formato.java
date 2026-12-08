package recursos;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilidades para mostrar datos "bonitos" en los JSP:
 * dinero al estilo colombiano y nombres de meses en español.
 */
public class Formato {

    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");

    // 2500000  ->  $2.500.000     |     1500.50  ->  $1.500,5
    public static String dinero(BigDecimal valor) {
        if (valor == null) {
            valor = BigDecimal.ZERO;
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(COLOMBIA);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("$#,##0.##", simbolos);
        return df.format(valor);
    }

    // 2026-12  ->  "diciembre de 2026"
    public static String mes(YearMonth ym) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", COLOMBIA);
        return ym.format(f);
    }
}
