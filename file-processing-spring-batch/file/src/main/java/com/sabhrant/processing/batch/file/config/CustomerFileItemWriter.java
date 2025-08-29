package com.sabhrant.processing.batch.file.config;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.sabhrant.processing.batch.file.entity.Customer;
import com.sabhrant.processing.batch.file.repository.CustomerRepository;

@Component
public class CustomerFileItemWriter implements ItemWriter<Customer> {

    @Autowired
    private CustomerRepository repository;

    @Override
    public void write(Chunk<? extends Customer> chunk) throws Exception {
        System.out.println("Thread Name : " + Thread.currentThread().getName());
        repository.saveAll(chunk);
    }

}
