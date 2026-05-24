package com.zhilvyuntu.knowledge.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class KnowledgeException extends RuntimeException {

    private final HttpStatus status;

    public KnowledgeException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public KnowledgeException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
