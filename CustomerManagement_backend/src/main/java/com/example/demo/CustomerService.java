package com.example.demo;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

	public CustomerRepository  repo ;
	
	public CustomerService(CustomerRepository repo) {
		this.repo=repo;
	}
	
	public Customer save(Customer c) { return repo.save(c); }
    public List<Customer> findAll() { return repo.findAll(); }
    public Optional<Customer> findById(Long id) { return repo.findById(id); }
    public void deleteById(Long id) { repo.deleteById(id); }
    
    public Customer update(Long id, Customer newData) {
        return repo.findById(id).map(c -> {
            c.setName(newData.getName());
            c.setEmail(newData.getEmail());
            c.setPhone(newData.getPhone());
            return repo.save(c);
        }).orElseThrow(() -> new RuntimeException("Customer not found with id " + id));
    }
    
    
}	
