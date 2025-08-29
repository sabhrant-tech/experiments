package com.sabhrant.batch.processing.file.config;

import java.util.List;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.SimpleStepBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.sabhrant.batch.processing.file.entity.Customer;
import com.sabhrant.batch.processing.file.repository.CustomerRepository;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import lombok.AllArgsConstructor;

@Configuration
@EnableBatchProcessing
@AllArgsConstructor
public class FileApplicationConfig {

    private CustomerRepository repository;

    @Bean
    public FlatFileItemReader<Customer> reader() {
        FlatFileItemReader<Customer> result = new FlatFileItemReader<>();
        result.setResource(new FileSystemResource("/src/main/resources/Customers.csv"));
        result.setName("Customer CSV Reader");
        result.setLinesToSkip(1);
        result.setLineMapper(lineMapper());
        return result;
    }

    private LineMapper<Customer> lineMapper() {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setStrict(false);
        tokenizer.setNames("id", "firstName", "lastName", "email", "gender", "contactNo", "country", "dob");

        BeanWrapperFieldSetMapper<Customer> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Customer.class);

        DefaultLineMapper<Customer> result = new DefaultLineMapper<>();
        result.setFieldSetMapper(fieldSetMapper);
        result.setLineTokenizer(tokenizer);
        return result;
    }

    @Bean
    public CustomerFileItemProcessor processor() {
        return new CustomerFileItemProcessor();
    }

    @Bean
    public RepositoryItemWriter<Customer> writer() {
        RepositoryItemWriter<Customer> result = new RepositoryItemWriter<>();
        result.setRepository(repository);
        result.setMethodName("save");
        return result;
    }

    @Bean
    public Step fileReadingStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("customer-csv-loader-step", jobRepository)
        .<Customer, Customer>chunk(10, transactionManager)
        .reader(reader())
        .processor(processor())
        .writer(writer())
        .build();
    }

    @Bean
    public Job runJob(JobRepository jobRepository, @Qualifier("customer-csv-loader-step") Step step) {
        return new JobBuilder("customer-csv-loader-job", jobRepository)
        .incrementer(new RunIdIncrementer())
        .start(step)
        .build();
    }

    @Bean
    public OpenAPI defineOpenApi() {
        Server server = new Server();
        server.setUrl("http://localhost:8080/file-processing");
        server.setDescription("Development");

        Contact contact = new Contact();
        contact.setName("Sabhrant Srivastava");
        contact.setEmail("sabhrant.srivastava@email.com");

        Info information = new Info()
            .title("Employee Management System API")
            .version("1.0")
            .description("This API exposes endpoints to manage employees")
            .contact(contact);

        return new OpenAPI().info(information).servers(List.of(server));
    }
}
