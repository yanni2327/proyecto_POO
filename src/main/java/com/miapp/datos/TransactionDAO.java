package com.miapp.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.miapp.TransactionsView.Transaction;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class TransactionDAO {

    /**
     * Guarda una nueva transacción de venta en la base de datos.
     * La fecha de la venta se establece automáticamente por la base de datos (DEFAULT CURRENT_TIMESTAMP).
     * @param venta El objeto Transaction con los datos de la venta.
     * @param usuarioVenta El nombre del usuario que realizó la venta.
     * @return true si la venta se guardó exitosamente, false en caso contrario.
     */
    public boolean guardarVenta(Transaction venta, String usuarioVenta) {
        // SQL asume que la columna fecha_venta tiene DEFAULT CURRENT_TIMESTAMP
        String sql = "INSERT INTO historial_ventas (producto_nombre, items_vendidos, precio_unitario, cliente_nombre, tipo_pago, precio_total_linea, usuario_venta) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, venta.getProduct());
            pstmt.setInt(2, venta.getItems());

            // --- MANEJO DE PRECIOS CON COMA DECIMAL ---
            String precioUnitarioStrLimpio = venta.getPrice().replace(',', '.');
            String precioTotalStrLimpio = venta.getPriceTotal().replace(',', '.');
            // --- FIN DE MANEJO ---

            try {
                pstmt.setDouble(3, Double.parseDouble(precioUnitarioStrLimpio));
                pstmt.setDouble(6, Double.parseDouble(precioTotalStrLimpio));
            } catch (NumberFormatException e) {
                System.out.println("❌ Error al convertir precios a número para la transacción (DAO): " + e.getMessage());
                System.out.println("    Valores originales: Precio Unitario='" + venta.getPrice() + "', Precio Total='" + venta.getPriceTotal() + "'");
                e.printStackTrace();
                return false;
            }

            pstmt.setString(4, venta.getCustomer());
            pstmt.setString(5, venta.getType()); // Tipo de pago
            pstmt.setString(7, usuarioVenta);    // Usuario que realizó la venta

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        // Si tu clase Transaction tiene un método setId(int id), puedes usarlo aquí.
                        // Por ejemplo: venta.setId(generatedKeys.getInt(1));
                        System.out.println("Venta guardada en historial con ID: " + generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false; // No se afectaron filas

        } catch (SQLException e) {
            System.out.println("❌ Error SQL al guardar la transacción de venta: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) { // Catch genérico por si algo más falla (ej. ConexionMySQL.conectar() devuelve null)
             System.out.println("❌ Error inesperado al guardar la transacción de venta: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene todas las transacciones del historial para mostrarlas.
     * Formatea la fecha y los precios para una mejor visualización.
     * @return Una ObservableList de objetos Transaction.
     */
    public ObservableList<Transaction> getAllTransactions() {
        ObservableList<Transaction> transactionsList = FXCollections.observableArrayList();
        // Usamos DATE_FORMAT para obtener un String legible de la fecha/hora.
        // Ordenamos por fecha_venta descendente para ver las más recientes primero.
        String sql = "SELECT id_venta, DATE_FORMAT(fecha_venta, '%Y-%m-%d %H:%i:%s') as fecha_formateada, " +
                     "producto_nombre, items_vendidos, precio_unitario, cliente_nombre, tipo_pago, " +
                     "precio_total_linea, usuario_venta " +
                     "FROM historial_ventas ORDER BY fecha_venta DESC";

        try (Connection conn = ConexionMySQL.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Formatear los precios a String con dos decimales y usando punto como separador.
                // Esto es para la visualización en la clase Transaction.
                String precioUnitarioFormateado = String.format(java.util.Locale.US, "%.2f", rs.getDouble("precio_unitario"));
                String precioTotalFormateado = String.format(java.util.Locale.US, "%.2f", rs.getDouble("precio_total_linea"));

                // Creando el objeto Transaction.
                // Si tu constructor de Transaction no incluye usuario_venta, deberás ajustarlo o no pasarlo.
                Transaction tx = new Transaction(
                        rs.getInt("id_venta"),
                        rs.getString("fecha_formateada"),
                        rs.getString("producto_nombre"),
                        rs.getInt("items_vendidos"),
                        precioUnitarioFormateado,
                        rs.getString("cliente_nombre"),
                        rs.getString("tipo_pago"),
                        precioTotalFormateado
                        // ,rs.getString("usuario_venta") // Añade esto si tu constructor de Transaction lo soporta
                );
                transactionsList.add(tx);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al cargar el historial de transacciones: " + e.getMessage());
            e.printStackTrace();
        }
        return transactionsList;
    }
}