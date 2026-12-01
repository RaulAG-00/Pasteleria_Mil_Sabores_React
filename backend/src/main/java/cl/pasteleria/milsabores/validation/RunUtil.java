package cl.pasteleria.milsabores.validation;

/** Utilidades para el RUN chileno (misma lógica que validaciones.ts del frontend). */
public final class RunUtil {

    private RunUtil() {
    }

    /** "12.345.678-5" -> "123456785" */
    public static String limpiar(String run) {
        if (run == null) return "";
        return run.replace(".", "").replace("-", "").trim().toUpperCase();
    }

    /** "123456785" -> "12.345.678-5" */
    public static String formatear(String run) {
        String limpio = limpiar(run);
        if (limpio.length() < 2) return run;

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);

        StringBuilder conPuntos = new StringBuilder();
        for (int i = 0; i < cuerpo.length(); i++) {
            if (i > 0 && (cuerpo.length() - i) % 3 == 0) conPuntos.append('.');
            conPuntos.append(cuerpo.charAt(i));
        }
        return conPuntos + "-" + dv;
    }

    /** Valida el formato (7 u 8 dígitos + dígito verificador) y el dígito verificador (módulo 11). */
    public static boolean esValido(String run) {
        String limpio = limpiar(run);
        if (!limpio.matches("\\d{7,8}[0-9K]")) return false;

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplo;
            multiplo = (multiplo == 7) ? 2 : multiplo + 1;
        }

        int resto = 11 - (suma % 11);
        char dvEsperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dv == dvEsperado;
    }
}
