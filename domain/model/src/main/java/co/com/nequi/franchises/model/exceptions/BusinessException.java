package co.com.nequi.franchises.model.exceptions;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorType type;

    public BusinessException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }
}
