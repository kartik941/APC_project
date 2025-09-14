package com.ratemate.controller;

import com.ratemate.model.User;
import com.ratemate.repository.UserRepository;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class AuthController {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
		String username = payload.getOrDefault("username", "").trim();
		String password = payload.getOrDefault("password", "");
		if (username.isEmpty() || password.isEmpty()) {
			return ResponseEntity.badRequest().body("Username and password are required");
		}
		if (userRepository.existsByUsername(username)) {
			return ResponseEntity.status(409).body("Username already exists");
		}
		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password));
		user.setRoles("USER");
		userRepository.save(user);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
		String username = payload.getOrDefault("username", "").trim();
		String password = payload.getOrDefault("password", "");
		
		if (username.isEmpty() || password.isEmpty()) {
			return ResponseEntity.badRequest().body("Username and password are required");
		}
		
		User user = userRepository.findByUsername(username).orElse(null);
		if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
			return ResponseEntity.status(401).body("Invalid credentials");
		}
		
		Map<String, Object> response = Map.of(
			"username", user.getUsername(),
			"roles", user.getRoles(),
			"isAdmin", user.getRoles().contains("ADMIN")
		);
		
		return ResponseEntity.ok(response);
	}
}



