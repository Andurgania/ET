package museo.entretenido.validacion;

public class Validacion {
    private Validacion() {
    }

    public static void validarSeleccion(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    public static int leerEntero(String texto, String mensajeError) {
        if (texto == null) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
}
