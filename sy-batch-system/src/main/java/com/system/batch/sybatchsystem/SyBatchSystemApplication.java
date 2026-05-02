package com.system.batch.sybatchsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SyBatchSystemApplication {

    public static void main(String[] args) {
        // 스프링 배치의 실행 결과를 외부 어플리케이션(OS, 외부 스케줄러 등)에게 정확히 알리기 위한 표준 패턴
        // batch 0: 정상종료, 0이외의 값: 비정상종료
        System.exit(SpringApplication.exit(SpringApplication.run(SyBatchSystemApplication.class, args)));
    }

}
