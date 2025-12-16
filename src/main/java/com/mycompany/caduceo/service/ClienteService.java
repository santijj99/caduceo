package com.mycompany.caduceo.service;

import com.mycompany.caduceo.dao.ClienteDAO;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio que contiene la lógica de negocio para la gestión de clientes
 */
public class ClienteService {
    
    private final ClienteDAO clienteDAO;
    
    public ClienteService() {
        this.clienteDAO = new ClienteDAO();
    }
    
    /**
     * Agrega un nuevo cliente a la base de datos
     * @throws SQLException si el DNI ya existe o hay un error en la base de datos
     */
    public void agregarCliente(String dni, String nombre, String apellido, String direccion, 
                              String telefono, String email, String estadoNombre, String trabajo) throws SQLException {
        // Validar que el DNI no exista
        if (clienteDAO.existeDni(dni)) {
            throw new SQLException("El DNI ya existe en la base de datos.");
        }
        
        // Obtener el ID del estado
        Integer idEstado = clienteDAO.obtenerIdEstado(estadoNombre);
        if (idEstado == null || idEstado == -1) {
            throw new SQLException("El estado proporcionado no existe.");
        }
        
        // Insertar el cliente
        clienteDAO.insertarCliente(dni, nombre, apellido, direccion, telefono, email, idEstado, trabajo);
    }
    
    /**
     * Actualiza un cliente existente en la base de datos
     * @throws SQLException si el cliente no existe o hay un error en la base de datos
     */
    public void actualizarCliente(int id, String dni, String nombre, String apellido, String direccion, 
                                 String telefono, String email, String estadoNombre, String trabajo) throws SQLException {
        // Obtener el ID del estado
        Integer idEstado = clienteDAO.obtenerIdEstado(estadoNombre);
        if (idEstado == null || idEstado == -1) {
            throw new SQLException("El estado proporcionado no existe.");
        }
        
        // Actualizar el cliente
        clienteDAO.actualizarCliente(id, dni, nombre, apellido, direccion, telefono, email, idEstado, trabajo);
    }
    
    /**
     * Busca clientes según un criterio de búsqueda
     */
    public List<Object[]> buscarClientes(String busqueda) throws SQLException {
        return clienteDAO.buscarClientes(busqueda);
    }
    
    /**
     * Obtiene la lista de todos los estados disponibles
     */
    public List<String> obtenerEstados() throws SQLException {
        return clienteDAO.obtenerEstados();
    }
}

