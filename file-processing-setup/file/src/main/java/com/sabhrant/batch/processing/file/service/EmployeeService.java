package com.sabhrant.batch.processing.file.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sabhrant.batch.processing.file.dto.EmployeeDto;
import com.sabhrant.batch.processing.file.dto.EmployeeMapper;
import com.sabhrant.batch.processing.file.dto.NewEmployeeDto;
import com.sabhrant.batch.processing.file.entity.Employee;
import com.sabhrant.batch.processing.file.exception.NotFoundException;
import com.sabhrant.batch.processing.file.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public EmployeeService(EmployeeRepository repository, EmployeeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<EmployeeDto> findAll() {
        return repository.findAll().stream().map(mapper::mapToEmployeeDto).toList();
    }

    public EmployeeDto findById(int id) {
        Optional<Employee> employee = repository.findById(id);
        if (employee.isEmpty()) {
            throw new NotFoundException("Employee not found with id: " + id);
        }
        return mapper.mapToEmployeeDto(employee.get());
    }

    public EmployeeDto save(NewEmployeeDto dto) {
        Employee employee = mapper.mapToEmployee(dto);
        return mapper.mapToEmployeeDto(repository.save(employee));
    }

    public EmployeeDto update(EmployeeDto employeeDto) {
        Employee employee = mapper.mapToEmployee(employeeDto);
        return mapper.mapToEmployeeDto(repository.save(employee));
    }

    public void deleteById(int id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Employee not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
