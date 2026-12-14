package museo.entretenido.model;

/**
 * Comportamiento de las modalidades que estiman cuántos guías necesitan
 * para su grupo de referencia.
 */
public interface EstimadorGuias {

    /** @return cantidad de guías necesarios para el grupo de referencia. */
    int calcularGuias();

    /** @return texto que se muestra en la columna Resultado, por ejemplo "2 guías". */
    String obtenerResultado();
}
