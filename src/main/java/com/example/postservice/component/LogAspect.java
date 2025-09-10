package com.example.postservice.component;

import com.example.microcore.model.ApiCallTraceContextHolder;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Component
@Aspect
@RequiredArgsConstructor
public class LogAspect {

    private final List<String> TRACE_METHODS = List.of("POST", "PUT", "DELETE");

    private final ObjectMapper objectMapper;

    @Around("execution(public * com.example.postservice.service.*Service.*(..))")
    public Object logging(ProceedingJoinPoint pjp) throws Throwable {

        log.info("| ============================== start - {} / {} ============================== |",
                pjp.getSignature().getDeclaringTypeName(), pjp.getSignature().getName());

        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        long end = System.currentTimeMillis();

        log.info("{} 메소드 수행시간 : {}", pjp.getSignature().getName(), end - start);
        log.info("| ============================== finished - {} / {} ============================== |",
                pjp.getSignature().getDeclaringTypeName(), pjp.getSignature().getName()); //패키지 경로 + 메소드 명

        return result;
    }

    @Before("execution(public * com.example.postservice.service.*Service.*(..))")
    public void logApiCall(JoinPoint joinPoint) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String httpMethod = request.getMethod();

        // POST, PUT, PATCH, DELETE 인 경우 tran_src 저장
        if (TRACE_METHODS.contains(httpMethod)) {
            String uri = request.getRequestURI();
            String methodName = joinPoint.getSignature().getName();
            String controllerName = joinPoint.getTarget().getClass().getSimpleName();

            // 호출 경로 정보 생성
            String fullPath = httpMethod + " " + uri + " → " + controllerName + "." + methodName + "()";

            // ThreadLocal에 API 호출 경로 저장
            ApiCallTraceContextHolder.set(fullPath);
        }
    }

    //추적 후 삭제
    @After("execution(public * com.example.postservice.service.*Service.*(..))")
    public void clearApiCallContext() {
        ApiCallTraceContextHolder.clear();
    }


    private Map<String, Object> parseResponseToMap(ResponseEntity<?> responseEntity) {
        try {
            Map<String, Object> parsedMap = objectMapper.readValue(
                    Objects.requireNonNull(responseEntity.getBody()).toString(), Map.class);
            parsedMap.put("status", responseEntity.getStatusCode());
            return parsedMap;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse the response body to Map", e);
        }
    }

    private Map<String, Object> getFailInfoMap(Exception ex) {
        Map<String, Object> failMap = new HashMap<>();
        failMap.put("status", "Fail");
        failMap.put("resultCode", this.getStatus(ex));
        failMap.put("message", ex.getMessage());

        return failMap;
    }

    private String getStatus(Exception ex) {
        if (ex instanceof ConstraintViolationException) {
            return "400";
        } else {
            return "500";
        }
    }
}