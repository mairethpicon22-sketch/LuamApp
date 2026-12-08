package recursos;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Convierte listas de Java en arreglos de JavaScript para los gráficos.
 *   ["Comida", "Transporte"]   o   [250000, 80000]
 * Los textos se escapan para que un nombre de categoría con comillas
 * o con <script> no rompa la página.
 */
public class Json {

    // Lista de textos  ->  ["texto 1", "texto 2"]
    public static String textos(Collection<String> lista) {
        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;
        for (String s : lista) {
            if (!primero) {
                sb.append(", ");
            }
            sb.append('"').append(escapar(s)).append('"');
            primero = false;
        }
        return sb.append(']').toString();
    }

    // Lista de números  ->  [250000, 80000.5]   (sin separador de miles)
    public static String numeros(Collection<BigDecimal> lista) {
        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;
        for (BigDecimal n : lista) {
            if (!primero) {
                sb.append(", ");
            }
            sb.append(n == null ? "0" : n.toPlainString());
            primero = false;
        }
        return sb.append(']').toString();
    }

    // Escapa los caracteres que romperían un texto entre comillas en JavaScript
    private static String escapar(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                case '<':  sb.append("\\u003c"); break;   // evita cerrar el <script>
                case '>':  sb.append("\\u003e"); break;
                case '&':  sb.append("\\u0026"); break;
                default:
                    if (ch < 0x20 || ch == '\u2028' || ch == '\u2029') {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }
}
