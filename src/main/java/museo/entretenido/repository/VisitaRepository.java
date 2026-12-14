package museo.entretenido.repository;

import museo.entretenido.dao.PersistenciaException;
import museo.entretenido.dao.VisitaDAO;
import museo.entretenido.model.Visita;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VisitaRepository {
    private final VisitaDAO dao;
    private final List<Visita> visitas = new ArrayList<>();

    public VisitaRepository(VisitaDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        List<Visita> leidas = dao.obtenerTodos();

        visitas.clear();
        visitas.addAll(leidas);
    }

    public List<Visita> listar() {
        return new ArrayList<>(visitas);
    }

    public void registrar(Visita nueva) throws PersistenciaException {
        validarCodigoUnico(nueva);
        dao.insertar(nueva);
        cargar();
    }

    public void actualizar(Visita visita) throws PersistenciaException {
        validarCodigoUnico(visita);
        dao.actualizar(visita);
        cargar();
    }

    public void eliminar(Visita visita) throws PersistenciaException {
        dao.eliminar(visita.getId());
        cargar();
    }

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

    public List<Visita> buscar(String texto, String tipo) {
        List<Visita> encontradas = new ArrayList<>();
        for (Visita visita : buscar(texto)) {
            if (visita.getTipo().equals(tipo)) {
                encontradas.add(visita);
            }
        }
        return encontradas;
    }

    public int totalGuias() {
        int total = 0;
        for (Visita visita : visitas) {
            total += visita.calcularGuias();
        }
        return total;
    }

    private void validarCodigoUnico(Visita visita) {
        for (Visita actual : visitas) {
            if (actual.getId() != visita.getId()
                    && actual.getCodigo().equalsIgnoreCase(visita.getCodigo())) {
                throw new IllegalArgumentException("Ya existe otra visita con el código " + visita.getCodigo() + ".");
            }
        }
    }
}
