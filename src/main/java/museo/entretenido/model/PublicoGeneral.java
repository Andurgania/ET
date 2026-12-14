package museo.entretenido.model;

/**
 * Visita de público general.
 * <p>
 * Regla: un guía por cada 25 visitantes o fracción.
 */
public class PublicoGeneral extends Visita {

    public static final String TIPO = "Público General";
    public static final int VISITANTES_POR_GUIA = 25;

    private int visitantes;

    public PublicoGeneral(String codigo, String nombre, int visitantes) {
        super(codigo, nombre);
        setVisitantes(visitantes);
    }

    public int getVisitantes() {
        return visitantes;
    }

    /** @param visitantes cantidad de visitantes del grupo, mayor que cero. */
    public void setVisitantes(int visitantes) {
        if (visitantes <= 0) {
            throw new IllegalArgumentException("Los visitantes deben ser un número positivo.");
        }
        this.visitantes = visitantes;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    /**
     * Ejemplo: 20 visitantes -> 20 / 25 = 0 y sobran 20 (una fracción) -> 1 guía.
     */
    @Override
    public int calcularGuias() {
        int guias = visitantes / VISITANTES_POR_GUIA;
        if (visitantes % VISITANTES_POR_GUIA != 0) {
            guias++;
        }
        return guias;
    }
}
