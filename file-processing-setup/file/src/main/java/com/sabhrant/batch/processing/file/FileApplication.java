package com.sabhrant.batch.processing.file;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
	tags = {
		@Tag(name="Employee Module", description = "Operations on employee data"),
		@Tag(name = "Product Module", description = "Operations on product data")
	}
)
@SpringBootApplication(scanBasePackages = {"com.sabhrant.batch.processing.file"})
public class FileApplication {

	public static void main(String[] args) {
		SpringApplication.run(FileApplication.class, args);
	}

}
