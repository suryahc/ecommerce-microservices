package com.shop.productservice;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final ProductRepository repo;
 public ProductController(ProductRepository repo){this.repo=repo;}
 @GetMapping public List<Product> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Product> get(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @PostMapping public ResponseEntity<?> create(@RequestBody Product p){
  if(p.getName()==null||p.getPrice()==null||p.getPrice().signum()<=0||p.getStock()<0) return ResponseEntity.badRequest().body(Map.of("error","valid name, positive price and non-negative stock required"));
  return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(p));
 }
 @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody Product input){
  return repo.findById(id).map(p->{p.setName(input.getName());p.setDescription(input.getDescription());p.setPrice(input.getPrice());p.setStock(input.getStock());return ResponseEntity.ok(repo.save(p));}).orElse(ResponseEntity.notFound().build());
 }
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
}
