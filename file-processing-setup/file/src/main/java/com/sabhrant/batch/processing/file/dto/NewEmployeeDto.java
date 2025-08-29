package com.sabhrant.batch.processing.file.dto;

import lombok.Builder;

@Builder
public record NewEmployeeDto(String firstName, String lastName) {

}
