package com.sabhrant.processing.batch.file.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabhrant.processing.batch.file.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByRegion(String region);
}
