package com.sabhrant.batch.processing.file.dto;

import lombok.Builder;

@Builder
public record EmployeeDto(int id, String firstName, String lastName) {

}
