package com.example.nosql;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

// one product document in the products collection
@Document(collection = "products")
public class Db21Product {

    @Id
    private String id; // Mongo fills this in on save

    private String name;
    private String category;

    @Field(targetType = FieldType.DECIMAL128) // exact decimal, not text
    private BigDecimal price;

    private int stock;

    public Db21Product() {
    }

    public Db21Product(String name, String category, BigDecimal price, int stock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }

    public void setPrice(BigDecimal price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return name + " (" + category + ") R" + price + ", stock " + stock;
    }
}