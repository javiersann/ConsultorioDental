package consultorio.validacion;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class BuscadorRegex {

    private BuscadorRegex() {
    }

    public static Pattern compilar(String regex, boolean ignorarMayusculas) {
        int banderas = ignorarMayusculas ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0;
        return Pattern.compile(regex, banderas);
    }


    public static List<MatchResult> buscar(String texto, Pattern patron) {
        List<MatchResult> resultados = new ArrayList<>();
        Matcher m = patron.matcher(texto);
        while (m.find()) {
            resultados.add(m.toMatchResult());
        }
        return resultados;
    }

 
    public static String reemplazar(String texto, Pattern patron, String reemplazo) {
        return patron.matcher(texto).replaceAll(reemplazo);
    }
}
