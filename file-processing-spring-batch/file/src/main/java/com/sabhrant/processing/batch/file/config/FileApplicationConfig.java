package com.sabhrant.processing.batch.file.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.partition.support.TaskExecutorPartitionHandler;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.sabhrant.processing.batch.file.entity.Customer;
import com.sabhrant.processing.batch.file.partition.ColumnRangePartitioner;

import lombok.AllArgsConstructor;

@Configuration
@EnableBatchProcessing
@AllArgsConstructor
public class FileApplicationConfig {
    private CustomerFileItemWriter writer;

    @Bean
    public FlatFileItemReader<Customer> reader() {
        FlatFileItemReader<Customer> result = new FlatFileItemReader<>();
        result.setResource(new FileSystemResource("file/src/main/resources/customers.csv"));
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

    /*@Bean
    public RepositoryItemWriter<Customer> writer() {
        RepositoryItemWriter<Customer> result = new RepositoryItemWriter<>();
        result.setRepository(repository);
        result.setMethodName("save");
        return result;
    }*/

    @Bean
    public ColumnRangePartitioner partitioner() {
        return new ColumnRangePartitioner();
    }

    @Bean
    public Step fileReadingSlaveStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("customer-csv-loader-slave-step", jobRepository)
            .<Customer, Customer>chunk(500, transactionManager)
            .reader(reader())
            .processor(processor())
            .writer(writer)
            .build();
    }

    @Bean
    public Step fileReadingMasterStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("customer-csv-loader-master-step", jobRepository)
        .partitioner("customer-csv-loader-slave-step", partitioner())
        .partitionHandler(partitionerHandler(jobRepository, transactionManager))
        .build();
    }

    private PartitionHandler partitionerHandler(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        TaskExecutorPartitionHandler result = new TaskExecutorPartitionHandler();
        result.setGridSize(4);
        result.setTaskExecutor(threadPoolTaskExecutor());
        result.setStep(fileReadingSlaveStep(jobRepository, transactionManager));
        return result;
    }

    @Bean
    public Job runJob(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new JobBuilder("customer-csv-loader-job", jobRepository)
            .incrementer(new RunIdIncrementer())
            .start(fileReadingMasterStep(jobRepository, transactionManager))
            .build();
    }

    public TaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor result = new SimpleAsyncTaskExecutor();
        result.setConcurrencyLimit(10);
        return result;
    }

    @Bean
    public TaskExecutor threadPoolTaskExecutor() {
        ThreadPoolTaskExecutor result = new ThreadPoolTaskExecutor();
        result.setMaxPoolSize(4);
        result.setCorePoolSize(2);
        result.setQueueCapacity(4);
        return result;
    }
}
