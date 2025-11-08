package com.example.demo.security;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Customer;
import com.example.demo.CustomerRepository;

@CrossOrigin(origins = "http://localhost:5173")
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

    // ✅ Register new user
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists!");
        }

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save user
        User savedUser = userRepository.save(user);

        // If role = CUSTOMER, create linked Customer record
        if ("ROLE_CUSTOMER".equals(savedUser.getRole())) {
            Customer customer = new Customer();
            customer.setName(savedUser.getUsername());
            customer.setEmail(savedUser.getUsername() + "@example.com");
            customer.setUser(savedUser);
            customerRepository.save(customer);
        }

        return ResponseEntity.ok("User registered successfully!");
    }

    // ✅ Login and return JWT + role + username
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        var existing = userRepository.findByUsername(user.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean matches = passwordEncoder.matches(user.getPassword(), existing.getPassword());
        if (!matches)
            return ResponseEntity.badRequest().body("Invalid password!");

        String token = jwtUtil.generateToken(existing.getUsername());

        // Return everything frontend needs
        return ResponseEntity.ok(
                Map.of(
                        "jwt", token,
                        "username", existing.getUsername(),
                        "role", existing.getRole()
                )
        );
    }
}
