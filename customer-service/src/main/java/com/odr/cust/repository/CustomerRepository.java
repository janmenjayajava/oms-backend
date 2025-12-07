package com.odr.cust.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.odr.cust.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer,Long> {
	
	boolean existsByEmail(String email);

}
