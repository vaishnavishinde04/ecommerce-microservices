package com.ecommerce.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecommerce.app.dto.CustomerRequestDTO;
import com.ecommerce.app.dto.CustomerResponseDTO;
import com.ecommerce.app.entity.Customer;
import com.ecommerce.app.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

//    public Customer saveCustomer(Customer customer) {
//        return customerRepository.save(customer);
//    }
    
    public CustomerResponseDTO saveCustomer(CustomerRequestDTO dto) {
    	
    	Customer customer = new Customer();
    	customer.setName(dto.getName());
    	customer.setEmail(dto.getEmail());
    	customer.setPhone(dto.getPhone());
    	
    	Customer saved = customerRepository.save(customer);
    	
    	return convertToDTO(saved);
    }

//    public List<Customer> getAllCustomers() {
//        return customerRepository.findAll();
//    }
    
    public List<CustomerResponseDTO> getAllCustomers() {
    	return customerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

//    public Customer getCustomerById(Long id) {
//        return customerRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Customer not found"));
//    }
    
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return convertToDTO(customer);
    }

//    public Customer updateCustomer(Long id, Customer customer) {
//        Customer existing = getCustomerById(id);
//        existing.setName(customer.getName());
//        existing.setEmail(customer.getEmail());
//        existing.setPhone(customer.getPhone());
//        return customerRepository.save(existing);
//    }
    
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO dto) {
    	
    	Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    	existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhone(dto.getPhone());
        Customer customer = customerRepository.save(existing);
        return convertToDTO(customer);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
    
    public CustomerResponseDTO convertToDTO(Customer customer) {
    	CustomerResponseDTO dto = new CustomerResponseDTO();
    	dto.setId(customer.getId());
    	dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setCreatedAt(customer.getCreatedAt());
        return dto;
    }
}