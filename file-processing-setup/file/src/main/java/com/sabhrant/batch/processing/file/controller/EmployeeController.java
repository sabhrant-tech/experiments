package com.sabhrant.batch.processing.file.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabhrant.batch.processing.file.dto.EmployeeDto;
import com.sabhrant.batch.processing.file.dto.NewEmployeeDto;
import com.sabhrant.batch.processing.file.entity.Employee;
import com.sabhrant.batch.processing.file.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Employee Module")
@RestController
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @Tag(name = "get", description = "GET methods of Employee APIs")
    @GetMapping("/employees")
    public List<EmployeeDto> findAllEmployees() {
        return service.findAll();
    }

    @Tag(name = "get", description = "Retrieve one employee")
    @GetMapping("/employees/{employeeId}")
    public EmployeeDto getEmployee(@Parameter(
                                        description = "Id of the employee to be retrieved", 
                                        required = true) @PathVariable int employeeId) {
        return service.findById(employeeId);
    }

    @PostMapping("/employees")
    public EmployeeDto addEmployee(@RequestBody NewEmployeeDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "Update an employee",
            description = "Update an existing employee. The response is updated Employee object with id, first name, and last name.")
    @PutMapping("/employees")
    public EmployeeDto updateEmployee(@RequestBody EmployeeDto dto) {
        return service.update(dto);
    }

    @ApiResponses({
        @ApiResponse(responseCode = "200", 
                     content = {@Content(mediaType = "application/json", schema = @Schema(implementation = Employee.class))}),
        @ApiResponse(responseCode = "404",
                     description = "Employee not found",
                     content = @Content)
    })
    @DeleteMapping("/employees/{employeeId}")
    public String deleteEmployee(@PathVariable int employeeId) {
        service.deleteById(employeeId);
        return "Deleted Employee with id: " + employeeId;
    }
}
