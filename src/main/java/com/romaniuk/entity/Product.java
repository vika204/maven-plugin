package com.romaniuk.entity;

public class Product {

    public static final String CATEGORY_CLOTHES = "CLOTHES";
    private static final int MAX_DISCOUNT = 50;

    private Long id;
    private String title;
    private Double price;
    private int quantity;
    private boolean isAvailable;

    public String getProductInfo() {
        return "Product: " + title + ", Price: " + price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}