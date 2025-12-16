package com.mycompany.caduceo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase utilitaria para gestionar la conexión a la base de datos
 */
public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://localhost/equipo";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";
    
    /**
     * Establece una conexión con la base de datos MySQL
     * @return Connection objeto de conexión, o null si falla
     */
    public static Connection getConnection() {
        try {
            // Cargar el driver de MySQL (aunque en versiones recientes puede no ser necesario)
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error en la conexión a la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}

