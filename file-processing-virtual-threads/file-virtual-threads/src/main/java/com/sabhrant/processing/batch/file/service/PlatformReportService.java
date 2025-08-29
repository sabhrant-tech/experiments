package com.sabhrant.processing.batch.file.service;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabhrant.processing.batch.file.entity.Customer;
import com.sabhrant.processing.batch.file.repository.CustomerRepository;
import com.sabhrant.processing.batch.file.util.CsvReportUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PlatformReportService {

    @Autowired
    private CustomerRepository repository;

    Executor executor = Executors.newFixedThreadPool(5);

    public void generateReportForRegion(String region) {
        executor.execute(() -> {
            log.info("generating report for region: {} | {}", region, Thread.currentThread());
            List<Customer> customers = repository.findByRegion(region);
            try {
                CsvReportUtil.writeCustomersToCsv(region, customers);
            } catch (Exception e) {
                log.error("Error writing report for region : " + region, e);
            }
        });
    }
}
