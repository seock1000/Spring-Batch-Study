package com.system.batch.sybatchsystem.chap02;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.infrastructure.support.transaction.ResourcelessTransactionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class CafeJobConfig {
    // JobRepository는 스프링 배치의 핵심 인터페이스 중 하나로, 배치 작업의 실행과 관련된 메타데이터를 저장하고 관리하는 역할을 합니다.
    private final JobRepository jobRepository;
    // PlatformTransactionManager는 트랜잭션 관리를 담당하는 인터페이스로, 배치 작업이 데이터베이스와 상호작용할 때 트랜잭션을 관리하는 데 사용됩니다.
    private final PlatformTransactionManager transactionManager;

    private int coffeeCount = 0;
    private final int ORDER_TARGET = 5;


    // batch 실행 명령: ./gradlew bootRun --args='--spring.batch.job.name=cafeJob'

    //1. openCafeStep: cafe 문을 연다
    //2. makeCoffeeStep: 커피 만들기(5잔)
    //3. closeCafeStep: 마감 청소 및 퇴근
    @Bean
    public Job cafeJob() {
        // 순서대로 build
        return new JobBuilder("cafeJob", jobRepository)
                .start(openCafeStep())
                .next(makeCoffeeStep())
                .next(closeCafeStep())
                .build();
    }


    @Bean
    public Step openCafeStep() {
        //스텝 이름과 jobRepository param 전달
        return new StepBuilder("openCafeStep", jobRepository)
                // task 방식 - 스텝에서 수행할 작업을 정의하는 방식 중 하나로, 간단한 작업을 수행할 때 사용됩니다. tasklet은 단일 작업을 수행하는 데 적합하며, 반복적으로 실행될 수 있습니다.
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("[open] 카페 문을 열었습니다.");
                    // 작업 완료시 RepeatStatus를 반환
                    // RepeatStatus.FINISHED: 작업이 완료되었음을 나타냅니다. 이 값을 반환하면 해당 스텝이 성공적으로 완료된 것으로 간주됩니다.
                    return RepeatStatus.FINISHED;
                    //}, transactionManager)
                    // 트랜잭션 매니저는 스텝에서 데이터베이스 작업이 필요한 경우 트랜잭션을 관리하는 데 사용됩니다. 하지만 이번 예제에서는 데이터베이스 작업이 없으므로 ResourcelessTransactionManager를 사용하여 트랜잭션 관리를 간단하게 처리할 수 있습니다.
                }, new ResourcelessTransactionManager())
                .build();
    }

    @Bean
    public Step makeCoffeeStep() {
        return new StepBuilder("makeCoffeStep", jobRepository)
                .tasklet(((contribution, chunkContext) -> {
                    coffeeCount++;
                    System.out.println("[make] 커피 " + coffeeCount + "잔 완성!");
                    if(coffeeCount < ORDER_TARGET) {
                        // 작업이 아직 완료되지 않았음을 나타냅니다. 이 값을 반환하면 해당 스텝이 계속해서 실행되어야 한다고 간주됩니다.
                        return RepeatStatus.CONTINUABLE;
                    } else {
                        System.out.println("[make] 모든 커피가 완성되었습니다.");
                        return RepeatStatus.FINISHED;
                    }
                }), transactionManager)
                .build();
    }

    @Bean
    public Step closeCafeStep() {
        return new StepBuilder("closeCafeStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("[close] 카페 문을 닫고 청소를 합니다.");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
