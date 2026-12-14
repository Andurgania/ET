package museo.entretenido.model;

/**
 * Datos comunes de todas las modalidades de visita del museo.
 * <p>
 * El identificador (id) vale 0 mientras la visita no ha sido almacenada.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 * <p>
 * Implementa EstimadorGuias: calcularGuias() es abstracto (cada subclase tiene
 * su propia regla) y obtenerResultado() arma el texto a partir de ese cálculo.
 */
public abstract class Visita implements EstimadorGuias {

    public static final int LARGO_MAXIMO_CODIGO = 20;
    public static final int LARGO_MAXIMO_NOMBRE = 80;

    private long id;
    private String codigo;
    private String nombre;

    protected Visita(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

    /** @return identificador de la visita (0 si aún no ha sido almacenada). */
    public long getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar la visita (no negativo). */
    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** @param codigo no puede ser nulo ni vacío; hasta 20 caracteres. */
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        if (codigo.trim().length() > LARGO_MAXIMO_CODIGO) {
            throw new IllegalArgumentException("El código admite hasta " + LARGO_MAXIMO_CODIGO + " caracteres.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    /** @param nombre texto descriptivo; no puede ser nulo ni vacío; hasta 80 caracteres. */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre admite hasta " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    /** @return tipo de la visita: "Escolar" o "Público General". */
    public abstract String getTipo();

    /** @return guías necesarios; cada subclase define su propia regla. */
    public abstract int calcularGuias();

    /**
     * Arma el texto del listado usando calcularGuias(), que cada subclase
     * implementa con su propia regla (polimorfismo).
     */
    @Override
    public String obtenerResultado() {
        int guias = calcularGuias();
        if (guias == 1) {
            return "1 guía";
        }
        return guias + " guías";
    }
}
