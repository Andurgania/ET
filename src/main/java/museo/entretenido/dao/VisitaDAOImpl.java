package museo.entretenido.dao;

import museo.entretenido.conexion.ConexionBD;
import museo.entretenido.model.Escolar;
import museo.entretenido.model.PublicoGeneral;
import museo.entretenido.model.Visita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de VisitaDAO para MySQL.
 * <p>
 * Cada método abre su conexión y cierra en un finally el ResultSet, el
 * PreparedStatement y la Connection, aunque ocurra un error.
 */
public class VisitaDAOImpl implements VisitaDAO {

    // Valores de la tabla tipo_visita (ver scripts/museo_mysql.sql).
    private static final int ID_TIPO_ESCOLAR = 1;
    private static final int ID_TIPO_PUBLICO_GENERAL = 2;

    private static final String SQL_SELECT = "SELECT id, id_tipo, codigo, nombre, visitantes FROM visita ORDER BY id";
    private static final String SQL_INSERT = "INSERT INTO visita (id_tipo, codigo, nombre, visitantes) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE visita SET codigo = ?, nombre = ?, visitantes = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM visita WHERE id = ?";

    @Override
    public List<Visita> obtenerTodos() throws PersistenciaException {
        List<Visita> lista = new ArrayList<>();

        try {
            Connection conexion = ConexionBD.getConnection();
            try {
                PreparedStatement sentencia = conexion.prepareStatement(SQL_SELECT);
                try {
                    ResultSet resultado = sentencia.executeQuery();
                    try {
                        while (resultado.next()) {
                            long id = resultado.getLong("id");
                            int idTipo = resultado.getInt("id_tipo");
                            String codigo = resultado.getString("codigo");
                            String nombre = resultado.getString("nombre");
                            int visitantes = resultado.getInt("visitantes");

                            // El id_tipo indica qué subclase se debe reconstruir.
                            Visita visita;
                            if (idTipo == ID_TIPO_ESCOLAR) {
                                visita = new Escolar(codigo, nombre, visitantes);
                            } else if (idTipo == ID_TIPO_PUBLICO_GENERAL) {
                                visita = new PublicoGeneral(codigo, nombre, visitantes);
                            } else {
                                throw new PersistenciaException("La visita con id " + id
                                        + " tiene un tipo desconocido (" + idTipo + ").");
                            }

                            visita.setId(id);
                            lista.add(visita);
                        }
                    } finally {
                        resultado.close();
                    }
                } finally {
                    sentencia.close();
                }
            } finally {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las visitas. Detalle: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public void insertar(Visita visita) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            try {
                PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERT);
                try {
                    sentencia.setInt(1, obtenerIdTipo(visita));
                    sentencia.setString(2, visita.getCodigo());
                    sentencia.setString(3, visita.getNombre());
                    sentencia.setInt(4, obtenerVisitantes(visita));

                    // executeUpdate devuelve cuántas filas cambiaron: un INSERT debe agregar 1.
                    int filasAfectadas = sentencia.executeUpdate();
                    if (filasAfectadas != 1) {
                        throw new PersistenciaException("No se registró la visita: la base de datos no confirmó el cambio.");
                    }
                } finally {
                    sentencia.close();
                }
            } finally {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la visita. Detalle: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Visita visita) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            try {
                PreparedStatement sentencia = conexion.prepareStatement(SQL_UPDATE);
                try {
                    sentencia.setString(1, visita.getCodigo());
                    sentencia.setString(2, visita.getNombre());
                    sentencia.setInt(3, obtenerVisitantes(visita));
                    sentencia.setLong(4, visita.getId());

                    // Si nadie tenía ese id (por ejemplo, otra persona lo borró), cambian 0 filas.
                    int filasAfectadas = sentencia.executeUpdate();
                    if (filasAfectadas == 0) {
                        throw new PersistenciaException("No se actualizó: la visita ya no existe en la base de datos.");
                    }
                } finally {
                    sentencia.close();
                }
            } finally {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la visita. Detalle: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            try {
                PreparedStatement sentencia = conexion.prepareStatement(SQL_DELETE);
                try {
                    sentencia.setLong(1, id);

                    int filasAfectadas = sentencia.executeUpdate();
                    if (filasAfectadas == 0) {
                        throw new PersistenciaException("No se eliminó: la visita ya no existe en la base de datos.");
                    }
                } finally {
                    sentencia.close();
                }
            } finally {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la visita. Detalle: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Traduce la subclase del objeto al id_tipo que se guarda en la tabla. */
    private int obtenerIdTipo(Visita visita) throws PersistenciaException {
        if (visita instanceof Escolar) {
            return ID_TIPO_ESCOLAR;
        } else if (visita instanceof PublicoGeneral) {
            return ID_TIPO_PUBLICO_GENERAL;
        }
        throw new PersistenciaException("Tipo de visita no soportado.");
    }

    /** visitantes es atributo de cada subclase, por eso se obtiene según el tipo. */
    private int obtenerVisitantes(Visita visita) throws PersistenciaException {
        if (visita instanceof Escolar escolar) {
            return escolar.getVisitantes();
        } else if (visita instanceof PublicoGeneral general) {
            return general.getVisitantes();
        }
        throw new PersistenciaException("Tipo de visita no soportado.");
    }
}
