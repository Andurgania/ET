package museo.entretenido.validacion;

/**
 * Validaciones de los datos que el usuario escribe en el formulario.
 * <p>
 * Convierte el texto de los controles a los tipos que necesita el modelo.
 * Las reglas del negocio (obligatorios, largos, números positivos) las
 * revisan los métodos set del modelo.
 */
public class Validacion {

    private Validacion() {
    }

    /**
     * Comprueba que se haya elegido una opción en un ComboBox.
     *
     * @throws IllegalArgumentException con el mensaje indicado si no hay selección.
     */
    public static void validarSeleccion(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /**
     * Convierte un texto a número entero.
     *
     * @throws IllegalArgumentException con el mensaje indicado si el texto no es un entero.
     */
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
