package com.system.batch.sybatchsystem.chap06;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class EmailListenerConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final JobReportListener jobReportListener;

    @Bean
    public Job successEmailJob() {
        return new JobBuilder("successEmailJob", jobRepository)
                .start(
                        new StepBuilder("successEmailStep", jobRepository)
                                .tasklet(((contribution, chunkContext) -> RepeatStatus.FINISHED), transactionManager)
                                .build()
                )
                .listener(jobReportListener)
                .build();
    }

    @Bean
    public Job failEmailJob() {
        return new JobBuilder("failEmailJob", jobRepository)
                .start(
                        new StepBuilder("failEmailStep", jobRepository)
                                .tasklet(((contribution, chunkContext) -> {
                                    throw new RuntimeException("실패 이메일 작업 중 오류 발생");
                                }), transactionManager)
                                .build()
                )
                .listener(jobReportListener)
                .build();
    }
}
