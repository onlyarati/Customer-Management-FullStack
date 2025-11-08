package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.security.User;
import com.example.demo.security.UserRepository;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:5173") // ✅ Correct frontend origin
public class CustomerController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    // ✅ Create new customer (optional, admin-only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer c) {
        Customer saved = service.save(c);
        return ResponseEntity.ok(saved);
    }

    // ✅ Logged-in customer gets their own profile
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> getMyProfile(Authentication auth) {
        String username = auth.getName();
        User loggedUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only customers have linked profile
        Optional<Customer> optionalCustomer = customerRepository.findByUser(loggedUser);
        if (optionalCustomer.isEmpty()) {
            return ResponseEntity.badRequest().body("No customer profile linked to this user!");
        }

        return ResponseEntity.ok(optionalCustomer.get());
    }

    // ✅ Admin gets all customers, Customer gets only their own
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<?> getCustomers(Authentication auth) {
        String username = auth.getName();
        User loggedUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("ROLE_ADMIN".equals(loggedUser.getRole())) {
            return ResponseEntity.ok(customerRepository.findAll());
        } else {
            return ResponseEntity.ok(customerRepository.findByUser(loggedUser));
        }
    }

    // ✅ Update (Admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        try {
            Customer updated = service.update(id, customer);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // ✅ Delete (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
