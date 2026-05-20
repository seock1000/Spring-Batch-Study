## Spring Batch

배치란?
- **대량의 데이터를 정해진 시간에 일괄 자동 처리**하고 결과를 출력

Scheduler VS batch
--
Scheduler
- 간편한 구현
- 소량의 데이터 처리에 적절
    - 단순 LOOP 처리 -> OOM
    - 중간 오류 발생시 복구 난이도 높음
    - 현재 실행 건, 실행 시간 등 즉각적인 파악 어려움

Batch
- 대용량 특화: 데이터를 Chunk 단위로 처리 -> 안정적 메모리 사용량
- 견고함: 실패 시 메타데이터를 참조. 실패지점부터 재시작 가능
- 모니터링 & 통계: 프레임워크가 실행 이력을 전용 DB 테이블에 기록

Batch 실무 활용 예시
- 매출 통계 등 report 생성
- 정산 시스템: 결제 내역 바탕으로 정산금 지급
- 데이터 정리: 오래된 로그 삭제, 데이터 아카이빙
- 대규모 데이터 migration

---

### Spring Batch 6

- 표준화된 컴포넌트 제공
    - **Job**: 배치 처리의 최상위 단위
    - **Step**: Job을 구성하는 독립적인 작업 단계
    - **JobOperator**: Job을 실행시키는 엔진 역할
    - **ItemReader / Processor / Writer**: 데이터를 읽고, 가공하고, 쓰는 핵심 인터페이스
    - **JobRepository**: 배치 실행 과정(성공/실패/시간)을 DB에 기록하고 관리하는 저장소
    - **ExecutionContext**: 배치 실행 중 공유되는 데이터 저장소 (장애 발생 시 복구의 실마리)
- 다양한 데이터 소스 지원
    - RDB, JSON, XML 등
    - ItemReader, ItemWriter로 구현체 생성 가능
- 장애 복구
    - 실패 지점에서 재시작 가능
- 테스트 최적화
    - 스프링 테스트 툴 그대로 사용
- @Configuration으로 환경 설정 


---

### 핵심 컴포넌트 

![alt text](image.png)

### Job
- 일감
- 배치처리의 가장 큰 단위

### Step
- Job을 구성, 실제 작업의 단위
- 하나의 Job은 여러 Step으로 구성될 수 있음

### JobRepository
- 배치 실행에서 기록된 메타데이터(시작/종료시간, 성공/실패여부, 읽은 데이터 수)를 DB에 기록하고 조회
- 배치 작업 이후 모니터링 데이터 생성

### JobOperator
- JobLauncher 포함 중지/재시작 등 기능 제공 인터페이스
- 운영 조작 패널 역할
- 내부적으로 JobLauncher를 포함하여 Job 구동

---

### Spring Batch 메인 메서드

```java
public static void main(String[] args) {
        // 스프링 배치의 실행 결과를 외부 어플리케이션(OS, 외부 스케줄러 등)에게 정확히 알리기 위한 표준 패턴
        // batch 0: 정상종료, 0이외의 값: 비정상종료
        System.exit(SpringApplication.exit(SpringApplication.run(SyBatchSystemApplication.class, args)));
    }
```

---

### Tasklet 지향 처리

- tasklet: 작고 단순한 작업 하나
    - 단순하고 독립작업 처리 시 사용
    - 단발성 작업: 파일 관리, 단순 DB 작업, 알림 전송, shell script 실행 등
- Tasklet 인터페이스
    - 반환형: RepeatStatus
        - RepeatStatus.FINISHED: 모든 작업 완료. 종료
        - RepeatStatus.CONTINUABLE: 계속 작업 실행
    - param1 StepContribution: 현재 Step이 얼마나 진행됐는지 기록하는 객체
    - param2 ChunkContext: 작업 수행에 필요한 정보가 담긴 객체(JobParameter(외부) / ExcutionContext(이전단계))
- tasklet은 tasklet마다 하나의 트랜잭션 생성

- ResourcelessTransactionManager
    - DB와 연결되지 않은 껍데기만 있는 TransactionManager
    - 형식적인 트랜잭션매니저, DB Commit, Rollback은 수행하지 않음


---

### Chunk 지향 처리

- Chunk: 크고 무거운 데이터의 덩어리
- 대용량 처리시 유리 
    - 100만개의 데이터 처리시 작은 단위(ex. 100개)씩 처리
- 실패 시 chunk 단위 재처리
- Chunk 지향 인터페이스
    - ItemReader(읽고), ItemProcessor(가공하고), ItemWriter(쓰기) 구현하여 사용

- ItemReader
    - 데이터 저장소에서 데이터를 읽어오는 인터페이스
    - read() 메서드로 동작
        - item을 하나씩 read
        - null을 반환하면 해당 step의 읽기 종료

- ItemProcessor
    - 읽은 데이터를 가공할 때 사용
    - read 후 writer에 넘기기 위해 데이터 가공 처리
    - process() 메서드로 동작
        - item을 하나씩 read
        - null을 반환하면 해당 데이터는 writer로 넘기지 않고 삭제(filter) 처리

- ItemWriter
    - process로부터 전달받은 데이터를 최종 저장
    - 설정된 chunk size 만큼 데이터를 모았다가 write()로 bulk insert 처리


- Chunk의 마지막 판단 기준
    - 개발자가 종료를 알려주지 않고, 데이터의 끝을 감지하여 자동으로 종료
    - itemReader는 데이터를 하나씩 읽다가 마지막 데이터를 읽으면 null을 반환
    - ItemReader의 읽기 작업이 끝나면, ItemProcessor와 ItemWriter가 작업을 시작

---

### JobParameter

- 배치 실행 시점에 필요한 값을 동적으로 주입
- JobParameter
    - 배치 Job을 실행할 때, 외부에서 주입하는 파라미터 묶음
    - 동적인 값을 처리하기 위해 사용
    - 코드의 수정이나 재배포 필요가 없음

```bash
./gradlew bootRun --args='--spring.batch.job.name=simpleJob paramkey=paramvalue'
```

- @StepScope
    - Spring Bean으로 등록된 대상은 Spring Application이 로드될 때 Application Context에 등록
    - 배치에서 사용되며 Job Parameter를 받는 Bean은 파라미터를 외부에서 주입받기 때문에 Application 로드 시점에 Bean 생성이 불가능
    - 따라서, 지연된 Bean 생성으로 외부에서 주입받을 수 있도록 처리하는 역할


--- 

### Listener

- 배치 작업은 백그라운드로 실행되기 때문에 눈으로 확인이 어려움
- 배치의 주요 시점을 감지하여 원하는 로직을 끼워넣을 수 있도록 하는 인터페이스
- 역할
    - 모니터링, 알림 발송, 데이터 초기화 등

- JobExecutionListener
    - Job 전체의 Life Cycle 감시
    - beforeJob: Job 실행 직전에 실행
    - afterJob: Job 종료 직후에 실행

- StepExecutionListener
    - Step 실행의 시작, 종료 시점에 호출되는 인터페이스
    - beforeStep: Step 실행 직전에 실행
        - StepExcution 객체를 통해 Step의 메타데이터에 접근
        - Step 실행 전 사전 점검에 활용 등
    - afterStep: Step 종료 직후에 실행
        - 반환 값 조작 가능
        - 통계 확인 가능: getReadCount(), getWriteCount() 등

---

### Jenkins 연동

1. build 후 jar 절대경로 추출
```bash
    ./gradlew clean build -x test
```
2. Jenkins war 설치 및 Jenkins 설치 경로에서 실행

    [https://updates.jenkins.io/download/war/]

```bash
    java -jar jenkins.war --httpPort=9000
```

3. 실행 터미널에 표시되는 비밀번호로 localhost:9000 접속

4. Install Suggested Plugins로 플러그인 설치 -> Admin 계정 생성

5. Jenkins 배치등록

    5-1. 대시보드 메인에서 Create a Job 선택
    5-2. Freestyle Project 선택
    5-3. Build Step에서 Excute Shell 선택
    5-4. Shell Script 지정

        
        echo "[젠킨스] 정산 배치를 시작합니다."

        # 실습용 고정 날짜(강의 듣는 날짜 - 7) (나중엔 $(date ...) 명령어로 자동화 가능) 
        TARGET_DATE="2026-01-21"

        echo "정산 대상 날짜: $TARGET_DATE"

        # 자바 실행 (파라미터 주입)
        java -jar 해당 jar 파일의 절대 경로 \
            --job.name=settlementJob \
            targetDate=$TARGET_DATE \
            time=$(date +%s)
    
    5-5. Triggers -> Build periodically: Timezone과 cron 식 기입

        TZ=Asia/Seoul
        0 1 * * *
    

    