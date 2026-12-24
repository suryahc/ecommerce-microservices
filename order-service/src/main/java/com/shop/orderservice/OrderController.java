package com.shop.orderservice;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.*;
import java.math.BigDecimal;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderRepository repo; private final RestClient http;
 public OrderController(OrderRepository repo,@Value("${services.product-url}") String productUrl,@Value("${services.payment-url}") String paymentUrl){
  this.repo=repo; this.http=RestClient.builder().build(); this.productUrl=productUrl; this.paymentUrl=paymentUrl;
 }
 private final String productUrl; private final String paymentUrl;
 public record CreateOrder(Long userId,Long productId,Integer quantity){}
 public record ProductView(Long id,String name,BigDecimal price,Integer stock){}
 public record PaymentView(Long id,String status){}
 @GetMapping public List<Order> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Order> get(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @PostMapping public ResponseEntity<?> create(@RequestBody CreateOrder r){
  if(r.userId()==null||r.productId()==null||r.quantity()==null||r.quantity()<1)return ResponseEntity.badRequest().body(Map.of("error","userId, productId and positive quantity required"));
  try {
   ProductView product=http.get().uri(productUrl+"/api/products/"+r.productId()).retrieve().body(ProductView.class);
   if(product==null)return ResponseEntity.status(404).body(Map.of("error","product not found"));
   if(product.stock()<r.quantity())return ResponseEntity.badRequest().body(Map.of("error","insufficient stock"));
   Order o=new Order();o.setUserId(r.userId());o.setProductId(r.productId());o.setQuantity(r.quantity());o.setTotalAmount(product.price().multiply(BigDecimal.valueOf(r.quantity())));o.setStatus("PAYMENT_PENDING");
   o=repo.save(o);
   Map<?,?> payment=http.post().uri(paymentUrl+"/api/payments").contentType(MediaType.APPLICATION_JSON)
    .body(Map.of("orderId",o.getId(),"userId",r.userId(),"amount",o.getTotalAmount())).retrieve().body(Map.class);
   o.setPaymentId(((Number)payment.get("id")).longValue());o.setStatus("CONFIRMED");o=repo.save(o);
   return ResponseEntity.status(HttpStatus.CREATED).body(o);
  } catch(Exception ex){return ResponseEntity.status(502).body(Map.of("error","downstream service failed","detail",ex.getMessage()));}
 }
 @PatchMapping("/{id}/cancel") public ResponseEntity<?> cancel(@PathVariable Long id){
  return repo.findById(id).map(o->{if("CONFIRMED".equals(o.getStatus())){o.setStatus("CANCELLED");return ResponseEntity.ok(repo.save(o));}return ResponseEntity.badRequest().body(Map.of("error","order cannot be cancelled in current status"));}).orElse(ResponseEntity.notFound().build());
 }
}
