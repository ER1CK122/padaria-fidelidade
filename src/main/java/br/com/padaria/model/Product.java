package br.com.padaria.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {
    private Integer id;
    private String name;
    private BigDecimal price;
    private String type;
    private int stock;
    private boolean redeemable;
    private Integer pointsCost; // nullable

    public Product() {}

    public Product(Integer id, String name, BigDecimal price, String type, int stock, boolean redeemable, Integer pointsCost) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.type = type;
        this.stock = stock;
        this.redeemable = redeemable;
        this.pointsCost = pointsCost;
    }

    // getters and setters

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean isRedeemable() { return redeemable; }
    public void setRedeemable(boolean redeemable) { this.redeemable = redeemable; }

    public Integer getPointsCost() { return pointsCost; }
    public void setPointsCost(Integer pointsCost) { this.pointsCost = pointsCost; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " - R$ " + price + (redeemable ? " (" + pointsCost + " pts)" : "");
    }
}
