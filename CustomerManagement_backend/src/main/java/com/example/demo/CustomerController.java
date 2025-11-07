package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.security.User;
import com.example.demo.security.UserRepository;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins="http://localhost:3000")
public class CustomerController {

	@Autowired
    private UserRepository userRepository;
	@Autowired
    private CustomerRepository customerRepository;
	private final CustomerService service;
	public CustomerController(CustomerService service) {
        this.service = service;
	}
	
	//create new customer
	@PostMapping
	public ResponseEntity<Customer> createCustomer(@RequestBody Customer c){
		Customer saved=service.save(c);
		return ResponseEntity.ok(saved);
	}
	
	@GetMapping("/customers")
	public ResponseEntity<?> getCustomers(Authentication auth) {
	    String username = auth.getName();
	    User loggedUser = userRepository.findByUsername(username).get();

	    if (loggedUser.getRole().equals("ROLE_ADMIN")) {
	        // Admin → view all customers
	        return ResponseEntity.ok(customerRepository.findAll());
	    } else {
	        // Customer → view only own data
	        return ResponseEntity.ok(
	                customerRepository.findByUser(loggedUser)
	        );
	    }
	}

	
	// READ ALL
    @GetMapping
    public List<Customer> getAllCustomers() {
        return service.findAll();
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        try {
            customer.setId(null); // ✅ ensures Hibernate uses existing entity, not detached one
            Customer updated = service.update(id, customer);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }


    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }


}
