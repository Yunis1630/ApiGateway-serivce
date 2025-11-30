package com.mini.erp.apiGateway_service.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.mini.erp..*(..))")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();

        String correlationId = UUID.randomUUID().toString();

        if (result instanceof Mono<?> mono) {
            return mono
                    .doOnSuccess(r -> logSuccess(joinPoint, start, correlationId))
                    .doOnError(e -> logError(joinPoint, start, correlationId, e));
        }

        if (result instanceof Flux<?> flux) {
            return flux
                    .doOnComplete(() -> logSuccess(joinPoint, start, correlationId))
                    .doOnError(e -> logError(joinPoint, start, correlationId, e));
        }

        logSuccess(joinPoint, start, correlationId);
        return result;
    }

    private void logSuccess(ProceedingJoinPoint joinPoint, long start, String correlationId) {
        long elapsed = System.currentTimeMillis() - start;
        log.info("[{}] Method: {} | Args: {} | ExecutionTime: {}ms | Status: SUCCESS",
                correlationId,
                joinPoint.getSignature().toShortString(),
                Arrays.toString(joinPoint.getArgs()),
                elapsed);
    }

    private void logError(ProceedingJoinPoint joinPoint, long start, String correlationId, Throwable e) {
        long elapsed = System.currentTimeMillis() - start;
        log.error("[{}] Method: {} | Args: {} | ExecutionTime: {}ms | Status: ERROR | Exception: {}",
                correlationId,
                joinPoint.getSignature().toShortString(),
                Arrays.toString(joinPoint.getArgs()),
                elapsed,
                e.getMessage(), e);
    }
}