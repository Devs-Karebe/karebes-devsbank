package karebs.backend.devsbank.core.exceptions;

public class BusinessException extends RuntimeException {

    private final String userMessage;
    private final String errorCode;

    public BusinessException(
            String technicalMessage,
            String userMessage,
            String errorCode) {

        super(technicalMessage);
        this.userMessage = userMessage;
        this.errorCode = errorCode;
    }

    public BusinessException(
            String technicalMessage,
            String userMessage,
            String errorCode,
            Throwable cause) {

        super(technicalMessage, cause);
        this.userMessage = userMessage;
        this.errorCode = errorCode;
    }

    public BusinessException(String message) {
        super(message);
        this.userMessage = message;
        this.errorCode = "BUSINESS_ERROR";
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }
}