package museo.entretenido.model;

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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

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

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (nombre.trim().length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre admite hasta " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public abstract String getTipo();

    public abstract int calcularGuias();

    @Override
    public String obtenerResultado() {
        int guias = calcularGuias();
        if (guias == 1) {
            return "1 guía";
        }
        return guias + " guías";
    }
}
