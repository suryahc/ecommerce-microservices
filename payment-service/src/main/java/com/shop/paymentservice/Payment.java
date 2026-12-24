package com.shop.paymentservice;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long orderId; private Long userId;
 private BigDecimal amount; private String status; private String reference; private Instant createdAt;
 @PrePersist void created(){createdAt=Instant.now();}
 public Long getId(){return id;} public Long getOrderId(){return orderId;} public Long getUserId(){return userId;} public BigDecimal getAmount(){return amount;} public String getStatus(){return status;} public String getReference(){return reference;} public Instant getCreatedAt(){return createdAt;}
 public void setOrderId(Long v){orderId=v;} public void setUserId(Long v){userId=v;} public void setAmount(BigDecimal v){amount=v;} public void setStatus(String v){status=v;} public void setReference(String v){reference=v;}
}
