package com.sabhrant.processing.batch.file.config;

import org.springframework.batch.item.ItemProcessor;

import com.sabhrant.processing.batch.file.entity.Customer;

public class CustomerFileItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) throws Exception {
        return customer;
    }

}