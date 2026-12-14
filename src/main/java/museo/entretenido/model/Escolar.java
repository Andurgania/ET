package museo.entretenido.model;

/**
 * Visita escolar.
 * <p>
 * Regla: un guía por cada 15 visitantes o fracción.
 */
public class Escolar extends Visita {

    public static final String TIPO = "Escolar";
    public static final int VISITANTES_POR_GUIA = 15;

    private int visitantes;

    public Escolar(String codigo, String nombre, int visitantes) {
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
     * Ejemplo: 20 visitantes -> 20 / 15 = 1 y sobran 5 (una fracción) -> 2 guías.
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
