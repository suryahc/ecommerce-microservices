package com.shop.userservice;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/users")
public class UserController {
 private final UserRepository repo;
 private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
 public UserController(UserRepository repo){this.repo=repo;}
 public record RegisterRequest(String name,String email,String password){}
 public record LoginRequest(String email,String password){}
 public record UserResponse(Long id,String name,String email){}
 @PostMapping("/register") public ResponseEntity<?> register(@RequestBody RegisterRequest r){
  if(r==null||r.name()==null||r.name().isBlank()||r.email()==null||r.email().isBlank()||r.password()==null||r.password().length()<8) return ResponseEntity.badRequest().body(Map.of("error","name, email and password (8+ characters) are required"));
  if(repo.findByEmail(r.email()).isPresent()) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","email already registered"));
  User u=new User(); u.setName(r.name()); u.setEmail(r.email()); u.setPasswordHash(encoder.encode(r.password())); u=repo.save(u);
  return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(u.getId(),u.getName(),u.getEmail()));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody LoginRequest r){
  if(r==null||r.email()==null||r.email().isBlank()||r.password()==null||r.password().isBlank()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","invalid email or password"));
  Optional<User> found=repo.findByEmail(r.email());
  if(found.isEmpty()||found.get().getPasswordHash()==null||!encoder.matches(r.password(),found.get().getPasswordHash())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","invalid email or password"));
  User u=found.get();
  // Demo token only. Replace with signed JWT and gateway validation before production.
  return ResponseEntity.ok(Map.of("message","login successful","demoToken",UUID.randomUUID().toString(),"user",new UserResponse(u.getId(),u.getName(),u.getEmail())));
 }
 @GetMapping public List<UserResponse> all(){return repo.findAll().stream().map(u->new UserResponse(u.getId(),u.getName(),u.getEmail())).toList();}
}
