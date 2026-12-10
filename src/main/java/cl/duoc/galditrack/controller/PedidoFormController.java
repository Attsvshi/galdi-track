package cl.duoc.galditrack.controller;

import cl.duoc.galditrack.dao.PersistenciaException;
import cl.duoc.galditrack.model.Cliente;
import cl.duoc.galditrack.model.Coctel;
import cl.duoc.galditrack.model.CoffeeBreak;
import cl.duoc.galditrack.model.Pedido;
import cl.duoc.galditrack.model.Torta;
import cl.duoc.galditrack.repository.PedidoRepository;
import cl.duoc.galditrack.repository.PedidoRepositoryImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

public class PedidoFormController {

    @FXML
    private ComboBox<String> cbTipo;

    @FXML
    private TextField txtCodigo;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private ComboBox<String> cbFranja;

    @FXML
    private ComboBox<String> cbEstado;

    @FXML
    private ComboBox<Cliente> cbCliente;

    @FXML
    private CheckBox chkClienteNuevo;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private ComboBox<String> cbTipoCliente;

    @FXML
    private TitledPane tpTorta;

    @FXML
    private TextField txtPisos;

    @FXML
    private ComboBox<String> cbRelleno;

    @FXML
    private TitledPane tpCoctel;

    @FXML
    private TextField txtCanapes;

    @FXML
    private ComboBox<String> cbEstilo;

    @FXML
    private TitledPane tpCoffeeBreak;

    @FXML
    private TextField txtPersonas;

    @FXML
    private ComboBox<String> cbNivel;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;

    @FXML
    private Label lblMensaje;

    private PedidoRepository repository = new PedidoRepositoryImpl();
    private Pedido pedidoEditar;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                Torta.TIPO, Coctel.TIPO, CoffeeBreak.TIPO));
        cbFranja.setItems(FXCollections.observableArrayList(Pedido.FRANJAS));
        cbEstado.setItems(FXCollections.observableArrayList(Pedido.ESTADOS));
        cbEstado.setValue("PENDIENTE");

        cbTipoCliente.setItems(FXCollections.observableArrayList(Cliente.TIPOS));
        cbRelleno.setItems(FXCollections.observableArrayList(Torta.RELLENOS));
        cbEstilo.setItems(FXCollections.observableArrayList(Coctel.ESTILOS));
        cbNivel.setItems(FXCollections.observableArrayList(CoffeeBreak.NIVELES));

        configurarComboCliente();
        configurarListeners();
        actualizarPanelesPorTipo(null);
        actualizarCamposClienteNuevo(false);
    }

    public void setRepository(PedidoRepository repository) {
        if (repository != null) {
            this.repository = repository;
            cargarClientes();
        }
    }

    public void setPedidoEditar(Pedido pedido) {
        this.pedidoEditar = pedido;
        cargarClientes();

        if (pedido == null) {
            cbEstado.setValue("PENDIENTE");
            cbEstado.setDisable(true);
            txtCodigo.setDisable(false);
            cbTipo.setDisable(false);
            return;
        }

        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);
        cbTipo.setValue(pedido.getTipo());
        cbTipo.setDisable(true);
        dpFecha.setValue(pedido.getFechaEntrega());
        cbFranja.setValue(pedido.getFranja());
        cbEstado.setValue(pedido.getEstado());
        cbEstado.setDisable(false);

        chkClienteNuevo.setSelected(false);
        chkClienteNuevo.setDisable(true);
        cbCliente.setDisable(true);
        actualizarCamposClienteNuevo(false);

        if (pedido.getCliente() != null) {
            cbCliente.setValue(pedido.getCliente());
            txtRut.setText(pedido.getCliente().getRut());
            txtNombre.setText(pedido.getCliente().getNombreCompleto());
            txtTelefono.setText(pedido.getCliente().getTelefono());
            cbTipoCliente.setValue(pedido.getCliente().getTipoCliente());
        }

        actualizarPanelesPorTipo(pedido.getTipo());

        if (pedido instanceof Torta torta) {
            txtPisos.setText(String.valueOf(torta.getPisos()));
            cbRelleno.setValue(torta.getRelleno());
        } else if (pedido instanceof Coctel coctel) {
            txtCanapes.setText(String.valueOf(coctel.getCanapes()));
            cbEstilo.setValue(coctel.getEstilo());
        } else if (pedido instanceof CoffeeBreak coffee) {
            txtPersonas.setText(String.valueOf(coffee.getPersonas()));
            cbNivel.setValue(coffee.getNivelServicio());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void configurarComboCliente() {
        cbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                if (cliente == null) {
                    return "";
                }
                return cliente.getNombreCompleto() + " (" + cliente.getRut() + ")";
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });

        cbCliente.valueProperty().addListener((obs, oldVal, seleccionado) -> {
            if (seleccionado != null && !chkClienteNuevo.isSelected()) {
                txtRut.setText(seleccionado.getRut());
                txtNombre.setText(seleccionado.getNombreCompleto());
                txtTelefono.setText(seleccionado.getTelefono());
                cbTipoCliente.setValue(seleccionado.getTipoCliente());
            }
        });
    }

    private void configurarListeners() {
        cbTipo.valueProperty().addListener((obs, oldVal, nuevoTipo) ->
                actualizarPanelesPorTipo(nuevoTipo));

        chkClienteNuevo.selectedProperty().addListener((obs, oldVal, esNuevo) -> {
            actualizarCamposClienteNuevo(esNuevo);
            if (esNuevo) {
                cbCliente.getSelectionModel().clearSelection();
                txtRut.clear();
                txtNombre.clear();
                txtTelefono.clear();
                cbTipoCliente.getSelectionModel().clearSelection();
            } else if (cbCliente.getValue() != null) {
                Cliente sel = cbCliente.getValue();
                txtRut.setText(sel.getRut());
                txtNombre.setText(sel.getNombreCompleto());
                txtTelefono.setText(sel.getTelefono());
                cbTipoCliente.setValue(sel.getTipoCliente());
            }
        });
    }

    private void actualizarPanelesPorTipo(String tipo) {
        boolean esTorta = Torta.TIPO.equals(tipo);
        boolean esCoctel = Coctel.TIPO.equals(tipo);
        boolean esCoffee = CoffeeBreak.TIPO.equals(tipo);

        tpTorta.setDisable(!esTorta);
        tpCoctel.setDisable(!esCoctel);
        tpCoffeeBreak.setDisable(!esCoffee);
    }

    private void actualizarCamposClienteNuevo(boolean habilitar) {
        txtRut.setDisable(!habilitar);
        txtNombre.setDisable(!habilitar);
        txtTelefono.setDisable(!habilitar);
        cbTipoCliente.setDisable(!habilitar);
        if (pedidoEditar == null) {
            cbCliente.setDisable(habilitar);
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = repository.obtenerClientes();
            cbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los clientes: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String tipo = cbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de pedido.");
            }

            String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
            LocalDate fecha = dpFecha.getValue();
            String franja = cbFranja.getValue();
            String estado = cbEstado.getValue() != null ? cbEstado.getValue() : "PENDIENTE";

            if (pedidoEditar == null) {
                Pedido.validarFechaNoAnteriorAHoy(fecha);
            }

            Cliente cliente = obtenerClienteDesdeFormulario();
            Pedido pedidoConstruido = construirPedido(tipo, codigo, fecha, franja, estado, cliente);

            if (pedidoEditar == null) {
                repository.insertar(pedidoConstruido);
            } else {
                repository.actualizar(pedidoConstruido);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Cliente obtenerClienteDesdeFormulario() throws PersistenciaException {
        if (pedidoEditar != null && pedidoEditar.getCliente() != null) {
            return pedidoEditar.getCliente();
        }

        if (chkClienteNuevo.isSelected()) {
            Cliente nuevo = new Cliente(
                    txtRut.getText() != null ? txtRut.getText().trim() : "",
                    txtNombre.getText() != null ? txtNombre.getText().trim() : "",
                    txtTelefono.getText() != null ? txtTelefono.getText().trim() : "",
                    cbTipoCliente.getValue()
            );
            Cliente existente = repository.buscarClientePorRut(nuevo.getRut());
            if (existente != null) {
                return existente;
            }
            return nuevo;
        }

        Cliente seleccionado = cbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente o marcar 'Registrar cliente nuevo'.");
        }
        return seleccionado;
    }

    private Pedido construirPedido(String tipo, String codigo, LocalDate fecha,
                                   String franja, String estado, Cliente cliente) {
        Pedido pedido;

        if (Torta.TIPO.equals(tipo)) {
            int pisos = parsearEntero(txtPisos.getText(), "La cantidad de pisos debe ser un número entero.");
            String relleno = cbRelleno.getValue();
            pedido = new Torta(codigo, fecha, franja, cliente, pisos, relleno);
        } else if (Coctel.TIPO.equals(tipo)) {
            int canapes = parsearEntero(txtCanapes.getText(), "La cantidad de canapés debe ser un número entero.");
            String estilo = cbEstilo.getValue();
            pedido = new Coctel(codigo, fecha, franja, cliente, canapes, estilo);
        } else if (CoffeeBreak.TIPO.equals(tipo)) {
            int personas = parsearEntero(txtPersonas.getText(), "La cantidad de personas debe ser un número entero.");
            String nivel = cbNivel.getValue();
            pedido = new CoffeeBreak(codigo, fecha, franja, cliente, personas, nivel);
        } else {
            throw new IllegalArgumentException("Tipo de pedido no válido.");
        }

        pedido.setEstado(estado);
        return pedido;
    }

    private int parsearEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void onCancelar() {
        guardado = false;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-ok");
        if (!lblMensaje.getStyleClass().contains("mensaje-error")) {
            lblMensaje.getStyleClass().add("mensaje-error");
        }
        lblMensaje.setText(mensaje);
    }
}