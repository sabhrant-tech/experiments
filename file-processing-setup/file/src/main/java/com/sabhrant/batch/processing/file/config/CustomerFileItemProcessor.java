package com.sabhrant.batch.processing.file.config;

import org.springframework.batch.item.ItemProcessor;

import com.sabhrant.batch.processing.file.entity.Customer;

public class CustomerFileItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) throws Exception {
        return customer;
    }

}
