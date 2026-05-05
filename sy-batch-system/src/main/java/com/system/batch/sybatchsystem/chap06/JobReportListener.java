package com.system.batch.sybatchsystem.chap06;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.annotation.BeforeJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobReportListener {

    private final EmailProvider emailProvider;

    @BeforeJob
    public void before(JobExecution jobExecution) {
        log.info("[JobReportListener] 배치가 시작됩니다. Job ID = {}", jobExecution.getJobInstanceId());
    }

    @AfterJob
    public void after(JobExecution jobExecution) {
        if(jobExecution.getStatus().equals(BatchStatus.FAILED)) {
            emailProvider.send(
                    "admin@google.co.kr",
                    "배치 실패 알림",
                    String.format("배치가 실패했습니다. Job ID = %d, Status = %s", jobExecution.getJobInstanceId(), jobExecution.getStatus())
            );
        } else {
            log.info("[JobReportListener] 배치가 성공적으로 완료되었습니다. Job ID = {}, Status = {}", jobExecution.getJobInstanceId(), jobExecution.getStatus());
        }
    }
}
