package co.com.nequi.franchises.usecase.validation;

import co.com.nequi.franchises.model.exceptions.BusinessException;
import co.com.nequi.franchises.model.exceptions.ErrorType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import reactor.core.publisher.Mono;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NameValidator {
    private static final int MAX_LENGTH = 120;

    public static Mono<String> validateName(String name) {
        return Mono.justOrEmpty(name)
                .map(String::trim)
                .filter(value -> !value.isEmpty() && value.length() <= MAX_LENGTH)
                .switchIfEmpty(Mono.error(() -> new BusinessException(ErrorType.INVALID_DATA,
                        "Name is required and must have at most 120 characters")));
    }
}