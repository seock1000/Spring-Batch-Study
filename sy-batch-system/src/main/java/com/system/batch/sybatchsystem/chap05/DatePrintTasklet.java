package com.system.batch.sybatchsystem.chap05;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@StepScope
@Component
@Slf4j
public class DatePrintTasklet implements Tasklet {

    private final String requestDate;

    // ''로 감싸야 문자열로 인식한다.
    public DatePrintTasklet(
            @Value("#{jobParameters['requestDate']}") String requestDate
    ) {
        this.requestDate = requestDate;
    }

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("외부에서 받은 파라미터 requestDate = {}", requestDate);
        log.info("{} 날짜의 데이터를 처리합니다.", requestDate);

        return RepeatStatus.FINISHED;
    }
}
