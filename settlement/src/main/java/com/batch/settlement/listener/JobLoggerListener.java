package com.batch.settlement.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.annotation.BeforeJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
public class JobLoggerListener {

    private static final String START_MESSAGE = "[JOB START] Job Name: {}, Parameters: {}";
    private static final String END_MESSAGE = "[JOB END] Job Name: {}, Status : {}";

    @BeforeJob
    private void beforeJob(JobExecution jobExecution) {
        log.info("================================");
        log.info(START_MESSAGE, jobExecution.getJobInstance().getJobName(), jobExecution.getStatus());
        log.info("================================");
    }

    @AfterJob
    private void afterJob(JobExecution jobExecution) {
        long duration = Duration.between(
                jobExecution.getStartTime(),
                jobExecution.getEndTime()
        ).toMillis();

        log.info("================================");
        log.info(END_MESSAGE, jobExecution.getJobInstance().getJobName(), jobExecution.getStatus());
        log.info("Job Duration: {} ms", duration);
        log.info("================================");

        if(jobExecution.getStatus() == BatchStatus.FAILED) {
            log.error("Job {} failed with following exceptions: {}"
                    , jobExecution.getJobInstance().getJobName()
                    , jobExecution.getAllFailureExceptions()
            );
        }
    }
}
