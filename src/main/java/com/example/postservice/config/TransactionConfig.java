package com.example.postservice.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.interceptor.DefaultTransactionAttribute;
import org.springframework.transaction.interceptor.RollbackRuleAttribute;
import org.springframework.transaction.interceptor.RuleBasedTransactionAttribute;
import org.springframework.transaction.interceptor.TransactionInterceptor;


@Aspect
@Configuration
@RequiredArgsConstructor
@Slf4j
public class TransactionConfig {

    private final PlatformTransactionManager transactionManager;

    private final int READ_TIME_OUT = 20;
    private final int WRITE_TIME_OUT = 30;

    @Bean
    public TransactionInterceptor txAdvice() {
        TransactionInterceptor txAdvice = new TransactionInterceptor();

        List<RollbackRuleAttribute> rollbackRules = new ArrayList<>();
        rollbackRules.add(new RollbackRuleAttribute(Exception.class));

        //읽기 전용의 트랜잭션을 설정한다.
        DefaultTransactionAttribute readOnlyAttribute = new DefaultTransactionAttribute(
                TransactionDefinition.PROPAGATION_REQUIRED);
        readOnlyAttribute.setReadOnly(true);
        readOnlyAttribute.setTimeout(READ_TIME_OUT);

        // 롤백 트랜잭션을 설정한다.
        RuleBasedTransactionAttribute writeAttribute = new RuleBasedTransactionAttribute(
                TransactionDefinition.PROPAGATION_REQUIRED, rollbackRules);
        writeAttribute.setTimeout(WRITE_TIME_OUT);

        String readOnlyTransactionAttributesDefinition = readOnlyAttribute.toString();
        String writeTransactionAttributesDefinition = writeAttribute.toString();
        log.info("Read Only Attributes :: {}", readOnlyTransactionAttributesDefinition);
        log.info("Write Attributes :: {}", writeTransactionAttributesDefinition);

        // read-only
        Properties txAttributes = this.getReadOnlyTransactionAttributes();
        // write rollback-rule
        txAttributes.setProperty("*", writeTransactionAttributesDefinition);

        txAdvice.setTransactionAttributes(txAttributes);
        txAdvice.setTransactionManager(transactionManager);

        return txAdvice;
    }

    private Properties getReadOnlyTransactionAttributes() {
        Properties readOnlyTransactionAttributes = new Properties();
        readOnlyTransactionAttributes.setProperty("select*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("get*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("list*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("search*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("find*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("count*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("exists*", "PROPAGATION_REQUIRED,readOnly");
        readOnlyTransactionAttributes.setProperty("check*", "PROPAGATION_REQUIRED,readOnly");

        return readOnlyTransactionAttributes;
    }

    @Bean
    public Advisor txAdviceAdvisor() {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression("execution(* *..*.service..*.*(..))");
        return new DefaultPointcutAdvisor(pointcut, txAdvice());
    }
}