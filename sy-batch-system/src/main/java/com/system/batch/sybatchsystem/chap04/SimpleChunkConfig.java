package com.system.batch.sybatchsystem.chap04;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class SimpleChunkConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;


    @Bean
    public Job simpleJob() {
        return new JobBuilder("simpleJob", jobRepository)
                .start(simpleStep())
                .build();
    }

    @Bean
    public Step simpleStep() {
        return new StepBuilder("simpleStep", jobRepository)
                .<String, String>chunk(2)
                .reader(menuReader())
                .processor(menuProcessor())
                .writer(menuWriter())
                .build();
    }

    @Bean
    public ItemReader<String> menuReader() {
        return new ListItemReader<>(List.of("americano", "latte", "mocha", "cappuccino", "espresso"));
    }

    // ItemProcessor<Input Type, Output Type>
    @Bean
    public ItemProcessor<String, String> menuProcessor() {
        return item -> {
            log.info("Processing item: {}", item);
            return item.toUpperCase();
        };
    }

    @Bean
    public ItemWriter<String> menuWriter() {
        return items -> {
            log.info("chunk 쓰기 시작");
            for (String item : items) {
                log.info("Writing item: {}", item);
            }
            log.info("chunk 쓰기 완료");
        };
    }
}
