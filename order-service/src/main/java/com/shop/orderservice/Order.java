package com.shop.orderservice;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="orders")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long userId; private Long productId; private int quantity;
 private BigDecimal totalAmount; private String status; private Long paymentId; private Instant createdAt;
 @PrePersist void created(){createdAt=Instant.now();}
 public Long getId(){return id;} public Long getUserId(){return userId;} public Long getProductId(){return productId;} public int getQuantity(){return quantity;} public BigDecimal getTotalAmount(){return totalAmount;} public String getStatus(){return status;} public Long getPaymentId(){return paymentId;} public Instant getCreatedAt(){return createdAt;}
 public void setUserId(Long v){userId=v;} public void setProductId(Long v){productId=v;} public void setQuantity(int v){quantity=v;} public void setTotalAmount(BigDecimal v){totalAmount=v;} public void setStatus(String v){status=v;} public void setPaymentId(Long v){paymentId=v;}
}
