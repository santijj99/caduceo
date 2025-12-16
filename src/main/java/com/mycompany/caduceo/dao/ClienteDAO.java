package com.mycompany.caduceo.dao;

import com.mycompany.caduceo.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para operaciones de base de datos relacionadas con clientes
 */
public class ClienteDAO {
    
    /**
     * Verifica si un DNI ya existe en la base de datos
     */
    public boolean existeDni(String dni) throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE dni = ?";
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement stmt = cn.prepareStatement(sql)) {
                stmt.setString(1, dni);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Obtiene el ID de un estado por su nombre
     */
    public Integer obtenerIdEstado(String nombreEstado) throws SQLException {
        String sql = "SELECT id FROM estado_clientes WHERE nombre = ?";
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement consulta = cn.prepareStatement(sql)) {
                consulta.setString(1, nombreEstado);
                try (ResultSet rs = consulta.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    } else {
                        return -1; // Estado no encontrado
                    }
                }
            }
        }
    }
    
    /**
     * Inserta un nuevo cliente en la base de datos
     */
    public void insertarCliente(String dni, String nombre, String apellido, String direccion, 
                                String telefono, String email, int idEstado, String trabajo) throws SQLException {
        String sql = "INSERT INTO clientes (dni, nombre, apellido, direccion, telefono, email, id_estado_clientes, trabajo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement stmt = cn.prepareStatement(sql)) {
                stmt.setString(1, dni);
                stmt.setString(2, nombre);
                stmt.setString(3, apellido);
                stmt.setString(4, direccion);
                stmt.setString(5, telefono);
                stmt.setString(6, email);
                stmt.setInt(7, idEstado);
                stmt.setString(8, trabajo);
                
                stmt.executeUpdate();
            }
        }
    }
    
    /**
     * Actualiza un cliente existente en la base de datos
     */
    public void actualizarCliente(int id, String dni, String nombre, String apellido, String direccion, 
                                  String telefono, String email, int idEstado, String trabajo) throws SQLException {
        String sql = "UPDATE clientes SET dni = ?, nombre = ?, apellido = ?, direccion = ?, telefono = ?, email = ?, id_estado_clientes = ?, trabajo = ? WHERE id = ?";
        
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement stmt = cn.prepareStatement(sql)) {
                stmt.setString(1, dni);
                stmt.setString(2, nombre);
                stmt.setString(3, apellido);
                stmt.setString(4, direccion);
                stmt.setString(5, telefono);
                stmt.setString(6, email);
                stmt.setInt(7, idEstado);
                stmt.setString(8, trabajo);
                stmt.setInt(9, id);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected == 0) {
                    throw new SQLException("No se encontró el cliente con el ID proporcionado.");
                }
            }
        }
    }
    
    /**
     * Busca clientes según un criterio de búsqueda
     */
    public List<Object[]> buscarClientes(String busqueda) throws SQLException {
        List<Object[]> datos = new ArrayList<>();
        String sql;
        
        // Si la búsqueda está vacía, mostrar todos los clientes
        if (busqueda == null || busqueda.trim().isEmpty() || busqueda.equals("%")) {
            sql = "SELECT c.id, c.dni, c.nombre, c.apellido, c.direccion, c.telefono, c.email, c.trabajo, e.nombre AS estado_nombre "
                    + "FROM clientes c "
                    + "JOIN estado_clientes e ON c.id_estado_clientes = e.id "
                    + "ORDER BY c.id";
        } else {
            sql = "SELECT c.id, c.dni, c.nombre, c.apellido, c.direccion, c.telefono, c.email, c.trabajo, e.nombre AS estado_nombre "
                    + "FROM clientes c "
                    + "JOIN estado_clientes e ON c.id_estado_clientes = e.id "
                    + "WHERE c.dni LIKE ? "
                    + "OR CONCAT(c.apellido, ' ', c.nombre) LIKE ? "
                    + "ORDER BY c.id";
        }
        
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement stmt = cn.prepareStatement(sql)) {
                // Solo establecer parámetros si hay búsqueda
                if (busqueda != null && !busqueda.trim().isEmpty() && !busqueda.equals("%")) {
                    String pattern = busqueda + "%";
                    String pattern2 = "%" + busqueda + "%";
                    stmt.setString(1, pattern);
                    stmt.setString(2, pattern2);
                }
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Object[] fila = new Object[9];
                        fila[0] = rs.getInt("id");
                        fila[1] = rs.getString("dni");
                        fila[2] = rs.getString("apellido");
                        fila[3] = rs.getString("nombre");
                        fila[4] = rs.getString("direccion");
                        fila[5] = rs.getString("telefono");
                        fila[6] = rs.getString("email");
                        fila[7] = rs.getString("trabajo");
                        fila[8] = rs.getString("estado_nombre");
                        datos.add(fila);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }
        return datos;
    }
    
    /**
     * Obtiene la lista de todos los estados disponibles
     */
    public List<String> obtenerEstados() throws SQLException {
        List<String> estados = new ArrayList<>();
        String sql = "SELECT nombre FROM estado_clientes ORDER BY nombre";
        
        try (Connection cn = DatabaseConnection.getConnection()) {
            if (cn == null) {
                throw new SQLException("No se pudo establecer conexión con la base de datos.");
            }
            try (PreparedStatement stmt = cn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    estados.add(rs.getString("nombre"));
                }
            }
        }
        return estados;
    }
}

