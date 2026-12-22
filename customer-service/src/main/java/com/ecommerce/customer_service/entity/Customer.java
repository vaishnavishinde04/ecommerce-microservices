package com.ecommerce.customer_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {
    public enum Role { CUSTOMER, ADMIN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CUSTOMER;

    protected Customer() {}

    public Customer(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
}
