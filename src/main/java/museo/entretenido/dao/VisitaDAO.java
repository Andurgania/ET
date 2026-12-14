package museo.entretenido.dao;

import museo.entretenido.model.Visita;

import java.util.List;

public interface VisitaDAO {
    List<Visita> obtenerTodos() throws PersistenciaException;

    void insertar(Visita visita) throws PersistenciaException;

    void actualizar(Visita visita) throws PersistenciaException;

    void eliminar(long id) throws PersistenciaException;
}
