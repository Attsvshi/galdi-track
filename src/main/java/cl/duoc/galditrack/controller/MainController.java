package cl.duoc.galditrack.controller;

import cl.duoc.galditrack.dao.PersistenciaException;
import cl.duoc.galditrack.model.Pedido;
import cl.duoc.galditrack.repository.PedidoRepository;
import cl.duoc.galditrack.repository.PedidoRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Controlador de la vista principal: muestra la tabla de pedidos,
 * permite buscar en tiempo real y abre el formulario para crear o editar.
 * Solo habla con el repository, nunca con los DAO directamente.
 */
public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Pedido> tabla;

    @FXML
    private TableColumn<Pedido, String> colCodigo;

    @FXML
    private TableColumn<Pedido, String> colTipo;

    @FXML
    private TableColumn<Pedido, String> colCliente;

    @FXML
    private TableColumn<Pedido, String> colEstado;

    @FXML
    private TableColumn<Pedido, String> colPrecio;

    @FXML
    private Label lblMensaje;

    private final PedidoRepository repository = new PedidoRepositoryImpl();
    private final ObservableList<Pedido> listaPedidos = FXCollections.observableArrayList();
    private final FilteredList<Pedido> pedidosFiltrados = new FilteredList<>(listaPedidos, p -> true);
    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBuscador();
        tabla.setItems(pedidosFiltrados);
        cargarPedidos();
    }

    // Define qué dato muestra cada columna de la tabla
    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colCliente.setCellValueFactory(cell -> {
            if (cell.getValue().getCliente() == null) {
                return new SimpleStringProperty("");
            }
            return new SimpleStringProperty(
                    cell.getValue().getCliente().getNombreCompleto()
                            + " (" + cell.getValue().getCliente().getRut() + ")");
        });
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colPrecio.setCellValueFactory(cell ->
                new SimpleStringProperty(formatoPesos.format(cell.getValue().calcularPrecio())));
    }

    // Búsqueda en tiempo real por código, RUT o nombre del cliente (RF3)
    private void configurarBuscador() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            pedidosFiltrados.setPredicate(pedido -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                String codigo = pedido.getCodigo() != null ? pedido.getCodigo().toLowerCase() : "";
                String rut = (pedido.getCliente() != null && pedido.getCliente().getRut() != null)
                        ? pedido.getCliente().getRut().toLowerCase() : "";
                String nombre = (pedido.getCliente() != null && pedido.getCliente().getNombreCompleto() != null)
                        ? pedido.getCliente().getNombreCompleto().toLowerCase() : "";
                return codigo.contains(filtro) || rut.contains(filtro) || nombre.contains(filtro);
            });
        });
    }

    // Lee todos los pedidos desde la base de datos (a través del repository)
    private void cargarPedidos() {
        try {
            List<Pedido> pedidos = repository.obtenerTodos();
            listaPedidos.setAll(pedidos);
            limpiarMensaje();
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar pedidos: " + e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para eliminar.");
            return;
        }

        // Pide confirmación antes de borrar (RF5)
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + seleccionado.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            repository.eliminar(seleccionado.getCodigo());
            cargarPedidos();
            mostrarOk("Pedido " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError("No fue posible eliminar el pedido: " + e.getMessage());
        }
    }

    // Pasa el pedido seleccionado al siguiente estado y lo guarda (C6)
    @FXML
    private void onAvanzarEstado() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido para avanzar su estado.");
            return;
        }

        try {
            seleccionado.avanzarEstado();
            repository.actualizar(seleccionado);
            cargarPedidos();
            mostrarOk("Estado actualizado a " + seleccionado.getEstado() + " para " + seleccionado.getCodigo() + ".");
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Abre el formulario en una ventana secundaria; si pedidoEditar es null, es un pedido nuevo
    private void abrirFormulario(Pedido pedidoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/galditrack/view/pedido-form-view.fxml"));
            Parent root = loader.load();

            PedidoFormController controller = loader.getController();
            controller.setRepository(repository);
            controller.setPedidoEditar(pedidoEditar);

            Stage stage = new Stage();
            stage.setTitle(pedidoEditar == null ? "Nuevo pedido" : "Editar pedido");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarPedidos();
                mostrarOk(pedidoEditar == null
                        ? "Pedido registrado correctamente."
                        : "Pedido actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario de pedido: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-ok");
        if (!lblMensaje.getStyleClass().contains("mensaje-error")) {
            lblMensaje.getStyleClass().add("mensaje-error");
        }
        lblMensaje.setText(mensaje);
    }

    private void mostrarOk(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-error");
        if (!lblMensaje.getStyleClass().contains("mensaje-ok")) {
            lblMensaje.getStyleClass().add("mensaje-ok");
        }
        lblMensaje.setText(mensaje);
    }

    private void limpiarMensaje() {
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblMensaje.setText("");
    }
}