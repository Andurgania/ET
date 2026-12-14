package museo.entretenido.repository;

import museo.entretenido.dao.PersistenciaException;
import museo.entretenido.dao.VisitaDAO;
import museo.entretenido.model.Visita;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Centraliza las operaciones sobre las visitas y conserva la colección de dominio.
 * <p>
 * Depende de la interfaz VisitaDAO, no de una implementación concreta: recibe
 * el DAO en el constructor. No conoce controles de JavaFX ni muestra mensajes.
 */
public class VisitaRepository {

    private final VisitaDAO dao;
    private final List<Visita> visitas = new ArrayList<>();

    public VisitaRepository(VisitaDAO dao) {
        this.dao = dao;
    }

    /** Vuelve a leer todas las visitas desde la base de datos. */
    public void cargar() throws PersistenciaException {
        List<Visita> leidas = dao.obtenerTodos();
        // Solo si la lectura terminó bien se reemplaza la colección en memoria.
        visitas.clear();
        visitas.addAll(leidas);
    }

    /** @return una copia de todas las visitas cargadas. */
    public List<Visita> listar() {
        return new ArrayList<>(visitas);
    }

    /** Registra una visita nueva y, si se guardó, recarga la colección. */
    public void registrar(Visita nueva) throws PersistenciaException {
        validarCodigoUnico(nueva);
        dao.insertar(nueva);
        cargar();
    }

    /** Actualiza una visita existente (mismo id) y, si se guardó, recarga la colección. */
    public void actualizar(Visita visita) throws PersistenciaException {
        validarCodigoUnico(visita);
        dao.actualizar(visita);
        cargar();
    }

    /** Elimina la visita indicada y, si se eliminó, recarga la colección. */
    public void eliminar(Visita visita) throws PersistenciaException {
        dao.eliminar(visita.getId());
        cargar();
    }

    // ---------------------------------------------------------------- búsqueda

    /**
     * Busca por código o por nombre, sin distinguir mayúsculas.
     * Un texto vacío devuelve todas las visitas.
     */
    public List<Visita> buscar(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        List<Visita> encontradas = new ArrayList<>();
        for (Visita visita : visitas) {
            if (visita.getCodigo().toLowerCase(Locale.ROOT).contains(filtro)
                    || visita.getNombre().toLowerCase(Locale.ROOT).contains(filtro)) {
                encontradas.add(visita);
            }
        }
        return encontradas;
    }

    /**
     * Sobrecarga de buscar: además del texto, filtra por tipo
     * ("Escolar" o "Público General").
     */
    public List<Visita> buscar(String texto, String tipo) {
        List<Visita> encontradas = new ArrayList<>();
        for (Visita visita : buscar(texto)) {
            if (visita.getTipo().equals(tipo)) {
                encontradas.add(visita);
            }
        }
        return encontradas;
    }

    // ---------------------------------------------------------------- cálculos

    /**
     * Recorre la colección con objetos de ambos subtipos. Cada uno responde
     * calcularGuias() con su propia regla (polimorfismo).
     */
    public int totalGuias() {
        int total = 0;
        for (Visita visita : visitas) {
            total += visita.calcularGuias();
        }
        return total;
    }

    // ---------------------------------------------------------------- apoyo

    /**
     * Rechaza un código que ya use otra visita (sin distinguir mayúsculas).
     * Al editar se excluye la misma visita (mismo id), para que pueda conservar su código.
     */
    private void validarCodigoUnico(Visita visita) {
        for (Visita actual : visitas) {
            if (actual.getId() != visita.getId()
                    && actual.getCodigo().equalsIgnoreCase(visita.getCodigo())) {
                throw new IllegalArgumentException("Ya existe otra visita con el código " + visita.getCodigo() + ".");
            }
        }
    }
}
