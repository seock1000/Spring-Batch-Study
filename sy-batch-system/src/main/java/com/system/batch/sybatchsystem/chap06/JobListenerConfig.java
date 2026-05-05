package com.system.batch.sybatchsystem.chap06;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class JobListenerConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    private final MyAnnotationListener myAnnotationListener;
    private final MyJobListener myJobListener;


    @Bean
    public Job jobListenerSuccessJob() {
        return new JobBuilder("jobListenerSuccessJob", jobRepository)
                .start(jobListenerSuccessStep())
                .listener(myJobListener)
                .build();
    }

    @Bean
    public Job jobListenerFailJob() {
        return new JobBuilder("jobListenerFailJob", jobRepository)
                .start(jobListenerFailStep())
                .listener(myJobListener)
                .build();
    }

    @Bean
    public Job annotationListenerSuccessJob() {
        return new JobBuilder("annotationListenerSuccessJob", jobRepository)
                .start(jobListenerSuccessStep())
                .listener(myAnnotationListener)
                .build();
    }

    @Bean
    public Job annotationListenerFailJob() {
        return new JobBuilder("annotationListenerFailJob", jobRepository)
                .start(jobListenerFailStep())
                .listener(myAnnotationListener)
                .build();
    }

    @Bean
    public Step jobListenerSuccessStep() {
        return new StepBuilder("jobListenerSuccessStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("JobListener Success!");
                    return null;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step jobListenerFailStep() {
        return new StepBuilder("jobListenerFailStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("JobListener Fail!");
                    throw new RuntimeException("JobListener Fail!");
                }, transactionManager)
                .build();
    }
}
