package model;

import java.util.UUID;

public class Order {

    private final String id;
    private final String product;
    private final int quantity;
    private final double price;
    private final String status;

    public Order(String product, int quantity, double price) {
        this.id = UUID.randomUUID().toString();
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.status = "NEW";
    }

    public String getId()       { return id; }
    public String getProduct()  { return product; }
    public int    getQuantity() { return quantity; }
    public double getPrice()    { return price; }
    public String getStatus()   { return status; }

    public String toJson() {
        return String.format(
            "{\"id\":\"%s\",\"product\":\"%s\",\"quantity\":%d,\"price\":%.2f,\"status\":\"%s\"}",
            id, product, quantity, price, status
        );
    }

    @Override
    public String toString() {
        return "Order{id='" + id + "', product='" + product +
               "', quantity=" + quantity + ", price=" + price +
               ", status='" + status + "'}";
    }
}
