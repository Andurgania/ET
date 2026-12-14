package museo.entretenido.dao;

import museo.entretenido.model.Visita;

import java.util.List;

/**
 * Operaciones de almacenamiento de las modalidades de visita.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló.
 */
public interface VisitaDAO {

    /**
     * @return todas las visitas almacenadas, cada una como objeto de su tipo
     *         (Escolar o PublicoGeneral), con todos sus datos y su identificador.
     */
    List<Visita> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una visita nueva con todos sus datos.
     * El identificador lo genera la base de datos.
     */
    void insertar(Visita visita) throws PersistenciaException;

    /**
     * Modifica los datos de la visita que tiene el mismo identificador.
     */
    void actualizar(Visita visita) throws PersistenciaException;

    /**
     * Elimina la visita con el identificador indicado.
     */
    void eliminar(long id) throws PersistenciaException;
}
