package com.miapp; // O donde pongas tus modelos

public class VentaItemTemporal {
    private int itemId; // ID del producto en la tabla inventario
    private String nombreProducto;
    private int cantidadVendida;
    private double precioUnitarioVenta;
    private double subtotal;

    public VentaItemTemporal(int itemId, String nombreProducto, int cantidadVendida, double precioUnitarioVenta) {
        this.itemId = itemId;
        this.nombreProducto = nombreProducto;
        this.cantidadVendida = cantidadVendida;
        this.precioUnitarioVenta = precioUnitarioVenta;
        this.subtotal = cantidadVendida * precioUnitarioVenta;
    }

    // Getters (y Setters si permites modificar en el carrito, ej. cantidad)
    public int getItemId() { return itemId; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidadVendida() { return cantidadVendida; }
    public void setCantidadVendida(int cantidadVendida) { // Si permites cambiar cantidad
        this.cantidadVendida = cantidadVendida;
        this.subtotal = this.cantidadVendida * this.precioUnitarioVenta;
    }
    public double getPrecioUnitarioVenta() { return precioUnitarioVenta; }
    public double getSubtotal() { return subtotal; }

    // Para mostrar en la TableView (necesitas PropertyValueFactory compatibles)
    public String getNombreProductoProperty() { return nombreProducto; }
    public Integer getCantidadVendidaProperty() { return cantidadVendida; }
    public Double getPrecioUnitarioVentaProperty() { return precioUnitarioVenta; }
    public Double getSubtotalProperty() { return subtotal; }
}