package com.homelyhaat.aiassist.exception;

public class AiAssistRateLimitException extends RuntimeException {

    public AiAssistRateLimitException(String message) {
        super(message);
    }
}
