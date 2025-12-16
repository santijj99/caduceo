package com.mycompany.caduceo.controller;

import com.mycompany.caduceo.App;
import com.mycompany.caduceo.service.ClienteService;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador para la gestión de clientes
 */
public class ClienteController implements Initializable {

    @FXML
    private TextField txtBusqueda;
    @FXML
    private TableView<ClienteData> tablaClientes;
    @FXML
    private TableColumn<ClienteData, Integer> colId;
    @FXML
    private TableColumn<ClienteData, String> colDni;
    @FXML
    private TableColumn<ClienteData, String> colApellido;
    @FXML
    private TableColumn<ClienteData, String> colNombre;
    @FXML
    private TableColumn<ClienteData, String> colDireccion;
    @FXML
    private TableColumn<ClienteData, String> colTelefono;
    @FXML
    private TableColumn<ClienteData, String> colEmail;
    @FXML
    private TableColumn<ClienteData, String> colTrabajo;
    @FXML
    private TableColumn<ClienteData, String> colEstado;
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnActualizar;
    @FXML
    private Button btnBuscar;
    @FXML
    private Button btnLimpiar;

    private ClienteService clienteService;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        clienteService = new ClienteService();
        
        // Configurar las columnas de la tabla
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTrabajo.setCellValueFactory(new PropertyValueFactory<>("trabajo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        
        // Inicializar con búsqueda vacía para mostrar todos los clientes
        buscarClientes();
    }

    @FXML
    private void buscarClientes(ActionEvent event) {
        buscarClientes();
    }
    
    public void buscarClientes() {
        try {
            String busqueda = txtBusqueda.getText().trim();
            
            List<Object[]> datos = clienteService.buscarClientes(busqueda);
            ObservableList<ClienteData> clientes = FXCollections.observableArrayList();
            
            for (Object[] fila : datos) {
                ClienteData cliente = new ClienteData(
                    (Integer) fila[0],  // id
                    (String) fila[1],   // dni
                    (String) fila[2],   // apellido
                    (String) fila[3],   // nombre
                    (String) fila[4],   // direccion
                    (String) fila[5],   // telefono
                    (String) fila[6],   // email
                    (String) fila[7],   // trabajo
                    (String) fila[8]    // estado
                );
                clientes.add(cliente);
            }
            
            tablaClientes.setItems(clientes);
        } catch (SQLException e) {
            mostrarAlerta("Error", "Error al buscar clientes: " + e.getMessage() + "\nVerifique la conexión a la base de datos.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirDialogAgregar(ActionEvent event) {
        abrirDialogCliente(null);
    }

    @FXML
    private void abrirDialogEditar(ActionEvent event) {
        ClienteData clienteSeleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (clienteSeleccionado == null) {
            mostrarAlerta("Advertencia", "Por favor seleccione un cliente de la tabla para editar", Alert.AlertType.WARNING);
            return;
        }
        abrirDialogCliente(clienteSeleccionado);
    }

    private void abrirDialogCliente(ClienteData cliente) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(App.class.getResource("clienteDialog.fxml"));
            javafx.scene.Parent root = loader.load();
            
            ClienteDialogController controller = loader.getController();
            controller.setClienteControllerPrincipal(this);
            controller.cargarDatosCliente(cliente);
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle(cliente == null ? "Agregar Cliente" : "Editar Cliente");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(btnAgregar.getScene().getWindow());
            
            Scene scene = new Scene(root, 600, 400);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);
            
            controller.setDialogStage(dialogStage);
            
            dialogStage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir el diálogo: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void limpiarCampos() {
        txtBusqueda.clear();
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Clase interna para representar los datos del cliente en la tabla
    public static class ClienteData {
        private final Integer id;
        private final String dni;
        private final String apellido;
        private final String nombre;
        private final String direccion;
        private final String telefono;
        private final String email;
        private final String trabajo;
        private final String estado;

        public ClienteData(Integer id, String dni, String apellido, String nombre, 
                          String direccion, String telefono, String email, 
                          String trabajo, String estado) {
            this.id = id;
            this.dni = dni;
            this.apellido = apellido;
            this.nombre = nombre;
            this.direccion = direccion;
            this.telefono = telefono;
            this.email = email;
            this.trabajo = trabajo;
            this.estado = estado;
        }

        public Integer getId() { return id; }
        public String getDni() { return dni; }
        public String getApellido() { return apellido; }
        public String getNombre() { return nombre; }
        public String getDireccion() { return direccion; }
        public String getTelefono() { return telefono; }
        public String getEmail() { return email; }
        public String getTrabajo() { return trabajo; }
        public String getEstado() { return estado; }
    }
}

