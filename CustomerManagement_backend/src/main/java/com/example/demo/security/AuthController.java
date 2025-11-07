package com.example.demo.security;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Customer;
import com.example.demo.CustomerRepository;

@RestController
@RequestMapping("/auth")
public class AuthController {

	 @Autowired
	    private UserRepository userRepository;
	 @Autowired
	    private CustomerRepository customerRepository;

	    @Autowired
	    private PasswordEncoder passwordEncoder;
	    
	    @Autowired
	    private JwtUtil jwtUtil;
	    
	    @PostMapping("/register")
	    public ResponseEntity<?> register(@RequestBody User user) {
	        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
	            return ResponseEntity.badRequest().body("Username already exists!");
	        }

	        // Encrypt password
	        user.setPassword(passwordEncoder.encode(user.getPassword()));

	        // Save user first
	        User savedUser = userRepository.save(user);

	        // If the user role is CUSTOMER, create a Customer profile
	        if (savedUser.getRole().equals("ROLE_CUSTOMER")) {
	            Customer customer = new Customer();
	            customer.setName(savedUser.getUsername());
	            customer.setEmail(savedUser.getUsername() + "@example.com");
	            customer.setUser(savedUser);
	            customerRepository.save(customer);
	        }

	        return ResponseEntity.ok("User registered successfully!");
	    }

	    //login nn
	    @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody User user) {
	        var existing = userRepository.findByUsername(user.getUsername())
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        boolean matches = passwordEncoder.matches(user.getPassword(), existing.getPassword());
	        if (!matches)
	            return ResponseEntity.badRequest().body("Invalid password!");
	        
	        String token=jwtUtil.generateToken(existing.getUsername());
	        
	        return ResponseEntity.ok(Collections.singletonMap("jwt",token));
}
}
