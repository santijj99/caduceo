package com.mycompany.caduceo.controller;

import com.mycompany.caduceo.controller.ClienteController.ClienteData;
import com.mycompany.caduceo.service.ClienteService;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador para el diálogo de agregar/editar cliente
 */
public class ClienteDialogController implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtDni;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellido;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTrabajo;
    @FXML
    private ComboBox<String> cmbEstado;

    private ClienteService clienteService;
    private Integer clienteIdSeleccionado = null;
    private boolean guardado = false;
    private Stage dialogStage;
    private ClienteController clienteControllerPrincipal;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        clienteService = new ClienteService();
        cargarEstados();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setClienteControllerPrincipal(ClienteController controller) {
        this.clienteControllerPrincipal = controller;
    }

    public void setModoEdicion(boolean edicion) {
        if (edicion) {
            lblTitulo.setText("Editar Cliente");
        } else {
            lblTitulo.setText("Agregar Cliente");
        }
    }

    public void setClienteId(Integer id) {
        this.clienteIdSeleccionado = id;
    }

    public void cargarDatosCliente(ClienteData cliente) {
        if (cliente != null) {
            clienteIdSeleccionado = cliente.getId();
            txtDni.setText(cliente.getDni());
            txtNombre.setText(cliente.getNombre());
            txtApellido.setText(cliente.getApellido());
            txtDireccion.setText(cliente.getDireccion());
            txtTelefono.setText(cliente.getTelefono());
            txtEmail.setText(cliente.getEmail());
            txtTrabajo.setText(cliente.getTrabajo());
            cmbEstado.setValue(cliente.getEstado());
            setModoEdicion(true);
        } else {
            limpiarCampos();
            setModoEdicion(false);
        }
    }

    private void cargarEstados() {
        try {
            List<String> estados = clienteService.obtenerEstados();
            cmbEstado.setItems(FXCollections.observableArrayList(estados));
            if (!estados.isEmpty()) {
                cmbEstado.setValue(estados.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudieron cargar los estados: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void guardarCliente(ActionEvent event) {
        if (!validarCampos()) {
            return;
        }

        try {
            if (clienteIdSeleccionado == null) {
                // Agregar nuevo cliente
                clienteService.agregarCliente(
                    txtDni.getText().trim(),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtDireccion.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtEmail.getText().trim(),
                    cmbEstado.getValue(),
                    txtTrabajo.getText().trim()
                );
                mostrarAlerta("Éxito", "Cliente agregado correctamente", Alert.AlertType.INFORMATION);
            } else {
                // Actualizar cliente existente
                clienteService.actualizarCliente(
                    clienteIdSeleccionado,
                    txtDni.getText().trim(),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtDireccion.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtEmail.getText().trim(),
                    cmbEstado.getValue(),
                    txtTrabajo.getText().trim()
                );
                mostrarAlerta("Éxito", "Cliente actualizado correctamente", Alert.AlertType.INFORMATION);
            }
            
            guardado = true;
            if (clienteControllerPrincipal != null) {
                clienteControllerPrincipal.buscarClientes();
            }
            dialogStage.close();
        } catch (SQLException e) {
            mostrarAlerta("Error", "Error al guardar cliente: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        dialogStage.close();
    }

    private void limpiarCampos() {
        txtDni.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtDireccion.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtTrabajo.clear();
        clienteIdSeleccionado = null;
        
        if (!cmbEstado.getItems().isEmpty()) {
            cmbEstado.setValue(cmbEstado.getItems().get(0));
        }
    }

    private boolean validarCampos() {
        if (txtDni.getText().trim().isEmpty()) {
            mostrarAlerta("Validación", "El DNI es obligatorio", Alert.AlertType.WARNING);
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta("Validación", "El nombre es obligatorio", Alert.AlertType.WARNING);
            return false;
        }
        if (txtApellido.getText().trim().isEmpty()) {
            mostrarAlerta("Validación", "El apellido es obligatorio", Alert.AlertType.WARNING);
            return false;
        }
        if (cmbEstado.getValue() == null) {
            mostrarAlerta("Validación", "Debe seleccionar un estado", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public boolean fueGuardado() {
        return guardado;
    }
}

