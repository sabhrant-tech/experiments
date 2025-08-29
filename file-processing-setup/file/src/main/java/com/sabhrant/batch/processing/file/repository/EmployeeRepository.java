package com.sabhrant.batch.processing.file.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import com.sabhrant.batch.processing.file.entity.Employee;

@Repository
public interface EmployeeRepository extends ListCrudRepository<Employee, Integer>{

}
