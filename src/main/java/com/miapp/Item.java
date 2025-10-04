package com.miapp;

public class Item {
    private int id; // Para el ID de la base de datos
    private String product;
    private int items;
    private String distributorPrice; // Considera BigDecimal para precios
    private String distributor;
    private String price;            // Considera BigDecimal para precios
    private String type;
    private String state;

    // Constructor para cuando creas un nuevo item ANTES de guardarlo en BD (sin id)
    public Item(String product, int items, String distributorPrice, String distributor, String price, String type, String state) {
        this.product = product;
        this.items = items;
        this.distributorPrice = distributorPrice;
        this.distributor = distributor;
        this.price = price;
        this.type = type;
        this.state = state;
    }

    // Constructor para cuando cargas un item DESDE la BD (con id)
    public Item(int id, String product, int items, String distributorPrice, String distributor, String price, String type, String state) {
        this.id = id;
        this.product = product;
        this.items = items;
        this.distributorPrice = distributorPrice;
        this.distributor = distributor;
        this.price = price;
        this.type = type;
        this.state = state;
    }

    // Getters
    public int getId() { return id; }
    public String getProduct() { return product; }
    public int getItems() { return items; }
    public String getDistributorPrice() { return distributorPrice; }
    public String getDistributor() { return distributor; }
    public String getPrice() { return price; }
    public String getType() { return type; }
    public String getState() { return state; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setProduct(String product) { this.product = product; }
    public void setItems(int items) { this.items = items; }
    public void setDistributorPrice(String distributorPrice) { this.distributorPrice = distributorPrice; }
    public void setDistributor(String distributor) { this.distributor = distributor; }
    public void setPrice(String price) { this.price = price; }
    public void setType(String type) { this.type = type; }
    public void setState(String state) { this.state = state; }

    @Override
    public String toString() { // Útil para debugging
        return "Item{" +
               "id=" + id +
               ", product='" + product + '\'' +
               ", items=" + items +
               '}';
    }
}