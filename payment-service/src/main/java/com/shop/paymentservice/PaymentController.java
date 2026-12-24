package com.shop.paymentservice;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.math.BigDecimal;
@RestController @RequestMapping("/api/payments")
public class PaymentController {
 private final PaymentRepository repo;
 public PaymentController(PaymentRepository repo){this.repo=repo;}
 public record PaymentRequest(Long orderId,Long userId,BigDecimal amount){}
 @PostMapping public ResponseEntity<?> pay(@RequestBody PaymentRequest r){
  if(r.orderId()==null||r.userId()==null||r.amount()==null||r.amount().signum()<=0)return ResponseEntity.badRequest().body(Map.of("error","orderId, userId and positive amount required"));
  Payment p=new Payment();p.setOrderId(r.orderId());p.setUserId(r.userId());p.setAmount(r.amount());p.setStatus("SUCCESS");p.setReference("MOCK-"+UUID.randomUUID());
  return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(p));
 }
 @GetMapping public List<Payment> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Payment> get(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
}
