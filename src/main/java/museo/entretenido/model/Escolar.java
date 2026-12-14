package museo.entretenido.model;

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

    @Override
    public int calcularGuias() {
        int guias = visitantes / VISITANTES_POR_GUIA;
        if (visitantes % VISITANTES_POR_GUIA != 0) {
            guias++;
        }
        return guias;
    }
}
