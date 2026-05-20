package com.batch.settlement.scheduler;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Slf4j
@RequiredArgsConstructor
public class SettlementScheduler {

    private final JobOperator jobOperator;
    private final Job settlementJob; // 지정한 Job 명칭에 맞는 Job을 주입.

    @Scheduled(cron = "0 11 20 * * ?") // 매일 새벽 1시에 실행
    // JobOperator 예외 throws
    public void runSettlementJob() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("targetDate", LocalDate.now().minusDays(7).toString())
                .addLong("time", System.currentTimeMillis()) // 멱등성을 위해 같은 날짜로 재시도 해야하는 경우 정상 실행 되도록 현재 시간 추가(파라미터가 동일한 경우 배치가 실행되지 않을 수 있음)
                .toJobParameters();

        log.info("[SETTLEMENT SCHEDULER] 정산 배치 작업 실행::{}", jobParameters);

        jobOperator.start(settlementJob, jobParameters);
    }
}
