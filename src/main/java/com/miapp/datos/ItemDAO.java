package com.miapp.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.miapp.Item; // Asegúrate de que esta importación sea correcta y Item.java exista en com.miapp

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ItemDAO {

    public ObservableList<Item> getAllItems() {
        ObservableList<Item> itemsList = FXCollections.observableArrayList();
        String sql = "SELECT id, producto, items, precio_distribuidor, distribuidor, precio_venta, tipo, estado FROM inventario";

        try (Connection conn = ConexionMySQL.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                itemsList.add(new Item(
                        rs.getInt("id"),
                        rs.getString("producto"),
                        rs.getInt("items"),
                        rs.getString("precio_distribuidor"),
                        rs.getString("distribuidor"),
                        rs.getString("precio_venta"),
                        rs.getString("tipo"),
                        rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al cargar los artículos del inventario: " + e.getMessage());
            e.printStackTrace();
        }
        return itemsList;
    }

    public boolean addItem(Item item) {
        String sql = "INSERT INTO inventario (producto, items, precio_distribuidor, distribuidor, precio_venta, tipo, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, item.getProduct());
            pstmt.setInt(2, item.getItems());
            pstmt.setString(3, item.getDistributorPrice());
            pstmt.setString(4, item.getDistributor());
            pstmt.setString(5, item.getPrice());
            pstmt.setString(6, item.getType());
            pstmt.setString(7, item.getState());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        item.setId(generatedKeys.getInt(1)); // Asigna el ID generado al objeto Item
                    }
                }
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error al guardar el artículo en el inventario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteItem(int itemId) {
        String sql = "DELETE FROM inventario WHERE id = ?";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Error al eliminar el artículo con ID " + itemId + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateItem(Item item) {
        if (item.getId() == 0) {
            System.out.println("❌ Error: No se puede actualizar un artículo sin ID válido (ID es 0).");
            return false;
        }
        String sql = "UPDATE inventario SET producto = ?, items = ?, precio_distribuidor = ?, distribuidor = ?, precio_venta = ?, tipo = ?, estado = ? WHERE id = ?";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item.getProduct());
            pstmt.setInt(2, item.getItems());
            pstmt.setString(3, item.getDistributorPrice());
            pstmt.setString(4, item.getDistributor());
            pstmt.setString(5, item.getPrice());
            pstmt.setString(6, item.getType());
            pstmt.setString(7, item.getState());
            pstmt.setInt(8, item.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Error al actualizar el artículo con ID " + item.getId() + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualiza la cantidad de un ítem específico en la base de datos.
     * Si la nueva cantidad es negativa, se establece a 0.
     * @param itemId El ID del ítem a actualizar.
     * @param nuevaCantidad La nueva cantidad de ítems.
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean actualizarCantidadItem(int itemId, int nuevaCantidad) {
        int cantidadAActualizar = Math.max(0, nuevaCantidad); // No permitir stock negativo

        String sql = "UPDATE inventario SET items = ? WHERE id = ?"; // Corregido: nombre de tabla es 'inventario'
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Renombrado stmt a pstmt por convención
            pstmt.setInt(1, cantidadAActualizar);
            pstmt.setInt(2, itemId);
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) { // SQLException es más específico que Exception
            System.out.println("❌ Error al actualizar la cantidad del ítem con ID " + itemId + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene un objeto Item completo a partir de su nombre (búsqueda insensible a mayúsculas/minúsculas).
     * @param productName El nombre del producto a buscar (se ignorarán mayúsculas/minúsculas).
     * @return El objeto Item si se encuentra, o null si no existe o hay un error.
     */
    public Item getItemByName(String productName) {
        // Usamos LOWER() en la columna y en el parámetro para una búsqueda insensible a mayúsculas/minúsculas
        String sql = "SELECT id, producto, items, precio_distribuidor, distribuidor, precio_venta, tipo, estado FROM inventario WHERE LOWER(producto) = LOWER(?)";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, productName); // Ya no es necesario .toLowerCase() aquí si el SGBD maneja bien LOWER(?)
                                             // pero por seguridad o si la implementación de LOWER en el SGBD es particular,
                                             // pstmt.setString(1, productName.toLowerCase()); podría ser más robusto en algunos casos.
                                             // Lo dejo sin .toLowerCase() aquí para confiar en el LOWER(?) de SQL.

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Item(
                            rs.getInt("id"),
                            rs.getString("producto"),
                            rs.getInt("items"),
                            rs.getString("precio_distribuidor"),
                            rs.getString("distribuidor"),
                            rs.getString("precio_venta"),
                            rs.getString("tipo"),
                            rs.getString("estado")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al obtener el artículo por nombre (insensible) '" + productName + "': " + e.getMessage());
            e.printStackTrace();
        }
        return null; // No encontrado o error
    }

    // Opcional: Método para obtener la cantidad actual de un ítem por ID, si lo necesitas separado.
    public int obtenerCantidadItem(int itemId) {
        String sql = "SELECT items FROM inventario WHERE id = ?";
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("items");
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al obtener la cantidad del ítem con ID " + itemId + ": " + e.getMessage());
            e.printStackTrace();
        }
        return -1; // Indica error o ítem no encontrado
    }
}