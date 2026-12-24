package com.shop.productservice;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 private String description;
 @Column(nullable=false, precision=12, scale=2) private BigDecimal price;
 private int stock;
 public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;} public BigDecimal getPrice(){return price;} public int getStock(){return stock;}
 public void setName(String v){name=v;} public void setDescription(String v){description=v;} public void setPrice(BigDecimal v){price=v;} public void setStock(int v){stock=v;}
}
