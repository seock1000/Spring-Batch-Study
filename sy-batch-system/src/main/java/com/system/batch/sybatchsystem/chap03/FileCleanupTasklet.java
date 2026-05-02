package com.system.batch.sybatchsystem.chap03;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.io.File;
import java.time.LocalDate;

@Slf4j
@RequiredArgsConstructor
public class FileCleanupTasklet implements Tasklet {

    private final String rootPath;
    private final int retentionDays;

    // 오래된 로그 파일 삭제 로직
    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        LocalDate cutoffDate = LocalDate.now().minusDays(retentionDays);
        File folder = new File(rootPath);
        File[] files = folder.listFiles();

        if(files == null) {
            return RepeatStatus.FINISHED;
        }

        for(File file : files) {
            String name = file.getName();
            if(name.endsWith(".log") && name.length() >= 10) {
                // 일자만 추출
                String dateString = name.substring(name.lastIndexOf("_") + 1, name.lastIndexOf("."));
                LocalDate fileDate = LocalDate.parse(dateString);

                if(fileDate.isBefore(cutoffDate)) {
                    file.delete();
                    log.info("삭제된 log file: {}", name);
                }
            }
        }

        return RepeatStatus.FINISHED;
    }
}
