package museo.entretenido.controller;

import museo.entretenido.dao.PersistenciaException;
import museo.entretenido.dao.VisitaDAOImpl;
import museo.entretenido.model.Escolar;
import museo.entretenido.model.PublicoGeneral;
import museo.entretenido.model.Visita;
import museo.entretenido.repository.VisitaRepository;
import museo.entretenido.validacion.Validacion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controlador de la ventana principal: buscador, tabla, formulario y área de mensajes.
 * Accede a los datos únicamente a través de VisitaRepository.
 */
public class MainController {

    private static final String TODOS = "Todos";

    // El Repository depende de la interfaz VisitaDAO; aquí se elige la implementación MySQL.
    private final VisitaRepository repository = new VisitaRepository(new VisitaDAOImpl());

    // Única lista observable de la tabla: se crea una vez y solo se actualiza su contenido.
    private final ObservableList<Visita> filas = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblResumen;

    @FXML private TableView<Visita> tabla;
    @FXML private TableColumn<Visita, String> colCodigo;
    @FXML private TableColumn<Visita, String> colNombre;
    @FXML private TableColumn<Visita, String> colTipo;
    @FXML private TableColumn<Visita, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbTipo;
    @FXML private Label lblSinTipo;
    @FXML private VBox panelEscolar;
    @FXML private TextField txtVisitantesEscolar;
    @FXML private VBox panelGeneral;
    @FXML private TextField txtVisitantesGeneral;
    @FXML private Button btnGuardar;

    @FXML private Label lblMensaje;

    /** Visita que se está editando; null cuando el formulario registra una nueva. */
    private Visita visitaEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Escolar.TIPO, PublicoGeneral.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Escolar.TIPO, PublicoGeneral.TIPO));
        cbFiltroTipo.setValue(TODOS);
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> filtrar());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        // Polimorfismo: cada fila responde obtenerResultado() según su subclase.
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerResultado()));
        tabla.setItems(filas);
        tabla.setPlaceholder(new Label("No hay visitas para mostrar."));

        // Seleccionar una fila carga sus datos en el formulario.
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Filtrar al escribir.
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());

        limpiarFormulario();
        cargarDatos();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        txtCodigo.requestFocus();
        mostrarInfo("Formulario listo para registrar una nueva visita.");
    }

    @FXML
    private void onGuardar() {
        Visita visita;
        try {
            visita = crearVisitaDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (visitaEnEdicion == null) {
                repository.registrar(visita);
                filtrar();
                limpiarFormulario();
                mostrarExito(describir(visita) + " registrada correctamente.");
            } else {
                visita.setId(visitaEnEdicion.getId());
                repository.actualizar(visita);
                filtrar();
                limpiarFormulario();
                mostrarExito(describir(visita) + " actualizada correctamente.");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Operación cancelada. No se guardaron cambios.");
    }

    @FXML
    private void onEliminar() {
        Visita seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una visita de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + describir(seleccionada) + "?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText("Confirma la eliminación");
        // Cancelar o cerrar el cuadro con la X se interpretan como cancelación.
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            repository.eliminar(seleccionada);
            filtrar();
            limpiarFormulario();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Lee todas las visitas desde la base de datos y las muestra en la tabla. */
    private void cargarDatos() {
        try {
            repository.cargar();
            filtrar();
        } catch (PersistenciaException e) {
            filas.clear();
            actualizarResumen();
            mostrarError(e.getMessage());
        }
    }

    /**
     * Aplica el buscador y el filtro de tipo. No modifica la base de datos:
     * solo cambia qué filas se muestran.
     */
    private void filtrar() {
        String texto = txtBuscar.getText();
        String tipo = cbFiltroTipo.getValue();

        List<Visita> resultado;
        if (tipo == null || TODOS.equals(tipo)) {
            resultado = repository.buscar(texto);
        } else {
            resultado = repository.buscar(texto, tipo);
        }
        filas.setAll(resultado);
        actualizarResumen();
    }

    private void actualizarResumen() {
        lblResumen.setText("Mostrando " + filas.size() + " de " + repository.listar().size()
                + "  ·  Guías para todas las visitas: " + repository.totalGuias());
    }

    private Visita crearVisitaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        Validacion.validarSeleccion(tipo, "Selecciona el tipo de visita.");
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();

        if (Escolar.TIPO.equals(tipo)) {
            int visitantes = Validacion.leerEntero(txtVisitantesEscolar.getText(),
                    "Los visitantes deben ser un número entero, por ejemplo 20.");
            return new Escolar(codigo, nombre, visitantes);
        }
        int visitantes = Validacion.leerEntero(txtVisitantesGeneral.getText(),
                "Los visitantes deben ser un número entero, por ejemplo 20.");
        return new PublicoGeneral(codigo, nombre, visitantes);
    }

    private void cargarEnFormulario(Visita visita) {
        visitaEnEdicion = visita;
        cbTipo.setValue(visita.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(visita.getCodigo());
        txtNombre.setText(visita.getNombre());
        txtVisitantesEscolar.clear();
        txtVisitantesGeneral.clear();
        if (visita instanceof Escolar escolar) {
            txtVisitantesEscolar.setText(String.valueOf(escolar.getVisitantes()));
        } else if (visita instanceof PublicoGeneral general) {
            txtVisitantesGeneral.setText(String.valueOf(general.getVisitantes()));
        }
        btnGuardar.setText("Guardar cambios");
        mostrarInfo("Editando " + describir(visita) + ". Modifica los datos y presiona Guardar cambios.");
    }

    /** Muestra solo los campos del tipo seleccionado. */
    private void actualizarCamposPorTipo() {
        boolean esEscolar = Escolar.TIPO.equals(cbTipo.getValue());
        boolean esGeneral = PublicoGeneral.TIPO.equals(cbTipo.getValue());
        panelEscolar.setVisible(esEscolar);
        panelGeneral.setVisible(esGeneral);
        lblSinTipo.setVisible(!esEscolar && !esGeneral);
    }

    private void limpiarFormulario() {
        visitaEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtNombre.clear();
        txtVisitantesEscolar.clear();
        txtVisitantesGeneral.clear();
        btnGuardar.setText("Guardar");
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Visita visita) {
        return visita.getCodigo() + " · " + visita.getNombre() + " (" + visita.getTipo() + ")";
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
