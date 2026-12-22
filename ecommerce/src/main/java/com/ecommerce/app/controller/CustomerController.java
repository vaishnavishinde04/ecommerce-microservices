package com.ecommerce.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.ecommerce.app.dto.CustomerRequestDTO;
import com.ecommerce.app.dto.CustomerResponseDTO;
import com.ecommerce.app.entity.Customer;
import com.ecommerce.app.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public CustomerResponseDTO saveCustomer(@Valid @RequestBody CustomerRequestDTO customer) {
        return customerService.saveCustomer(customer);
    }

    @GetMapping("/{id}")
    public CustomerResponseDTO getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @PatchMapping("/{id}")
    public CustomerResponseDTO updateCustomer(@PathVariable Long id, @RequestBody CustomerRequestDTO customer) {
        return customerService.updateCustomer(id, customer);
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
    }

    @GetMapping
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerService.getAllCustomers();
    }
}