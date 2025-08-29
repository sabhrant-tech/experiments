package com.sabhrant.batch.processing.file.dto;

import org.mapstruct.Mapper;

import com.sabhrant.batch.processing.file.entity.Employee;

@Mapper(unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE,
        componentModel = "spring"
)
public class EmployeeMapper {

    public EmployeeDto mapToEmployeeDto(Employee employee) {
        return EmployeeDto.builder()
        .id(employee.getId())
        .firstName(employee.getFirstName())
        .lastName(employee.getLastName()).build();
    }

    public Employee mapToEmployee(EmployeeDto dto) {
        return Employee.builder()
        .id(dto.id())
        .firstName(dto.firstName())
        .lastName(dto.lastName()).build();
    }

    public Employee mapToEmployee(NewEmployeeDto dto) {
        return Employee.builder()
        .firstName(dto.firstName())
        .lastName(dto.lastName()).build();
    }
}
