/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DataBase;
/**
 *
 * @author rogger
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://localhost:3306/sistema_medico";
    private static final String USER = "root"; // Cambiar por tu usuario
    private static final String PASSWORD = "Tumagenesis69@"; // Cambiar por tu contraseña
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private static Connection connection = null;
    
    // Singleton pattern para conexión única
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName(DRIVER);
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexión establecida correctamente");
            } catch (ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "Error: Driver MySQL no encontrado.\n" + e.getMessage());
                e.printStackTrace();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error de conexión a la base de datos:\n" + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    // Cerrar la conexión
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Conexión cerrada");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error al cerrar la conexión: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    // Verificar si la conexión está activa
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    // Reconectar si es necesario
    public static Connection ensureConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = null; // Reset para forzar nueva conexión
                return getConnection();
            }
        } catch (SQLException e) {
            connection = null; // Reset para forzar nueva conexión
            return getConnection();
        }
        return connection;
    }
}