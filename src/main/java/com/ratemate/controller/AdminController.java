package com.ratemate.controller;

import com.ratemate.model.Item;
import com.ratemate.model.User;
import com.ratemate.repository.ItemRepository;
import com.ratemate.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public AdminController(ItemRepository itemRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    private boolean isAdmin(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return false;
        }
        
        try {
            String base64Credentials = authHeader.substring(6);
            String credentials = new String(java.util.Base64.getDecoder().decode(base64Credentials));
            String[] values = credentials.split(":", 2);
            
            if (values.length != 2) {
                return false;
            }
            
            String username = values[0];
            String password = values[1];
            
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
                return false;
            }
            
            return user.getRoles().contains("ADMIN");
        } catch (Exception e) {
            return false;
        }
    }
    
    @GetMapping("/items")
    public ResponseEntity<?> getAllItems(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAdmin(authHeader)) {
            return ResponseEntity.status(403).body("Access denied. Admin privileges required.");
        }
        return ResponseEntity.ok(itemRepository.findAll());
    }
    
    @PostMapping("/items")
    public ResponseEntity<?> createItem(@RequestBody Map<String, Object> payload, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAdmin(authHeader)) {
            return ResponseEntity.status(403).body("Access denied. Admin privileges required.");
        }
        
        Item item = new Item();
        item.setName((String) payload.get("name"));
        item.setDescription((String) payload.get("description"));
        item.setUrl((String) payload.get("url"));
        
        Item savedItem = itemRepository.save(item);
        return ResponseEntity.ok(savedItem);
    }
    
    @PutMapping("/items/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @RequestBody Map<String, Object> payload, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAdmin(authHeader)) {
            return ResponseEntity.status(403).body("Access denied. Admin privileges required.");
        }
        
        Optional<Item> optionalItem = itemRepository.findById(id);
        if (optionalItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Item item = optionalItem.get();
        item.setName((String) payload.get("name"));
        item.setDescription((String) payload.get("description"));
        item.setUrl((String) payload.get("url"));
        
        Item savedItem = itemRepository.save(item);
        return ResponseEntity.ok(savedItem);
    }
    
    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAdmin(authHeader)) {
            return ResponseEntity.status(403).body("Access denied. Admin privileges required.");
        }
        
        if (!itemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        itemRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
