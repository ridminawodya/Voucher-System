package com.vouchersystem.model;

public class LineItem {

    private String productId;
    private ProductSource source;
    private String name;
    private double price;
    private int quantity;

    public LineItem() {}

    public LineItem(String productId, ProductSource source, String name, double price, int quantity) {
        this.productId = productId;
        this.source = source;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public ProductSource getSource() { return source; }
    public void setSource(ProductSource source) { this.source = source; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getSubtotal() { return price * quantity; }
}
