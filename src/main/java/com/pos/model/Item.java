package com.pos.model;

public class Item {
    private int id;
    private String name, imagePath, code, category, status;
    private double cost, wholesalePrice, retailPrice, labelPrice, creditPrice;

    public Item() {}

    public Item(String name, String imagePath, String code, double cost, double wholesalePrice,
                double retailPrice, double labelPrice, double creditPrice, String category, String status) {
        this.name = name;
        this.imagePath = imagePath;
        this.code = code;
        this.cost = cost;
        this.wholesalePrice = wholesalePrice;
        this.retailPrice = retailPrice;
        this.labelPrice = labelPrice;
        this.creditPrice = creditPrice;
        this.category = category;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    public double getWholesalePrice() { return wholesalePrice; }
    public void setWholesalePrice(double wholesalePrice) { this.wholesalePrice = wholesalePrice; }
    public double getRetailPrice() { return retailPrice; }
    public void setRetailPrice(double retailPrice) { this.retailPrice = retailPrice; }
    public double getLabelPrice() { return labelPrice; }
    public void setLabelPrice(double labelPrice) { this.labelPrice = labelPrice; }
    public double getCreditPrice() { return creditPrice; }
    public void setCreditPrice(double creditPrice) { this.creditPrice = creditPrice; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}