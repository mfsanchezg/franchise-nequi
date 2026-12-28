package co.com.nequi.franchises.r2dbc.resilience;

import co.com.nequi.franchises.model.exceptions.TechnicalException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.reactor.timelimiter.TimeLimiterOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

@Component
public class DatabaseResilience {
    private final TimeLimiter timeLimiter = TimeLimiter.of(Duration.ofSeconds(2));

    private final CircuitBreaker circuitBreaker = CircuitBreaker.of("database",
            CircuitBreakerConfig.custom()
                    .slidingWindowSize(10)
                    .minimumNumberOfCalls(5)
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofSeconds(10))
                    .permittedNumberOfCallsInHalfOpenState(3)
                    .ignoreExceptions(DataIntegrityViolationException.class)
                    .build());

    private final Retry retry = Retry.of("database",
            RetryConfig.custom()
                    .maxAttempts(3)
                    .intervalFunction(IntervalFunction.ofExponentialBackoff(Duration.ofMillis(200), 2))
                    .retryExceptions(TimeoutException.class,
                            TransientDataAccessException.class,
                            DataAccessResourceFailureException.class)
                    .build());

    public <T> Mono<T> protectRead(Mono<T> operation) {
        return withTimeoutAndCircuitBreaker(operation)
                .transformDeferred(RetryOperator.of(retry))
                .onErrorMap(this::isUnavailable, this::toTechnicalException);
    }

    public <T> Flux<T> protectReadMany(Flux<T> operation) {
        return protectRead(operation.collectList())
                .flatMapIterable(items -> items);
    }

    public <T> Mono<T> protectWrite(Mono<T> operation) {
        return withTimeoutAndCircuitBreaker(operation)
                .onErrorMap(this::isUnavailable, this::toTechnicalException);
    }

    private <T> Mono<T> withTimeoutAndCircuitBreaker(Mono<T> operation) {
        return operation
                .transformDeferred(TimeLimiterOperator.of(timeLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker));
    }

    private boolean isUnavailable(Throwable error) {
        return error instanceof TimeoutException
                || error instanceof CallNotPermittedException
                || error instanceof TransientDataAccessException
                || error instanceof DataAccessResourceFailureException;
    }

    private Throwable toTechnicalException(Throwable error) {
        return new TechnicalException("Database is unavailable", error);
    }
}