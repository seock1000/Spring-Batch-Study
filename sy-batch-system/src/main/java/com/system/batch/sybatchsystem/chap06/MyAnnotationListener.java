package com.system.batch.sybatchsystem.chap06;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.annotation.BeforeJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MyAnnotationListener {

    @BeforeJob
    public void announceStart(JobExecution jobExecution) {
        log.info("[job 시작] Job ID = {}", jobExecution.getJobInstanceId());
    }

    @AfterJob
    public void announceEnd(JobExecution jobExecution) {
        log.info("[job 종료] Job ID = {}, Status = {}", jobExecution.getJobInstanceId(), jobExecution.getStatus());

        // BatchStatus
        // COMPLETED, FAILED, STARTING, STARTED, STOPPING, STOPPED, ABANDONED
        if(jobExecution.getStatus() == BatchStatus.FAILED) {
            log.warn("Job이 실패했습니다. 실패 원인을 분석하여 조치하세요.");
        } else {
            log.info("Job이 성공적으로 완료되었습니다.");
        }}
}
