package com.system.batch.sybatchsystem.chap06;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailProvider {

    public void send(String to, String subject, String message) {
        // 실습용으로 mail 전송 로직을 구현하는 대신 로그로 출력
        log.info("[메일 발송] To: {}, Subject: {}, Message: {}", to, subject, message);
    }
}
