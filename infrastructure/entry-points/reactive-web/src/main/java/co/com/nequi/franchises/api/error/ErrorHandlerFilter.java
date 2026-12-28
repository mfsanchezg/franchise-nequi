package co.com.nequi.franchises.api.error;

import co.com.nequi.franchises.api.dto.ErrorResponse;
import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import co.com.nequi.franchises.model.exceptions.TechnicalException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFilterFunction;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Component
public class ErrorHandlerFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {
    private static final Map<ErrorType, HttpStatus> STATUS_BY_TYPE = Map.of(
            ErrorType.INVALID_DATA, HttpStatus.BAD_REQUEST,
            ErrorType.NOT_FOUND, HttpStatus.NOT_FOUND,
            ErrorType.CONFLICT, HttpStatus.CONFLICT);

    @Override
    public Mono<ServerResponse> filter(ServerRequest request, HandlerFunction<ServerResponse> next) {
        return next.handle(request)
                .onErrorResume(BusinessException.class, error ->
                        respond(STATUS_BY_TYPE.get(error.getType()), error.getType().name(), error.getMessage()))
                .onErrorResume(ServerWebInputException.class, error ->
                        respond(HttpStatus.BAD_REQUEST, ErrorType.INVALID_DATA.name(), "Request body is invalid"))
                .onErrorResume(TechnicalException.class, error -> {
                    log.error("Dependency unavailable", error);
                    return respond(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "Try again later");
                })
                .onErrorResume(error -> {
                    log.error("Unexpected error", error);
                    return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected error");
                });
    }

    private Mono<ServerResponse> respond(HttpStatus status, String code, String message) {
        return ServerResponse.status(status).bodyValue(new ErrorResponse(code, message));
    }
}