package com.zhilvyuntu.backend.config;

import feign.FeignException;
import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> handleFeignException(FeignException ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        boolean timeout = ex instanceof RetryableException
                || message.toLowerCase().contains("timed out")
                || message.toLowerCase().contains("timeout");
        if (timeout) {
            error.put("error", "AI Service Timeout");
            error.put("message", "行程生成超时，AI 服务响应较慢，请稍后重试。");
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(error);
        }
        error.put("error", "AI Service Error");
        error.put("message", message);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handleRestClientException(RestClientException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "AI Service Error");
        error.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        boolean timeout = message.toLowerCase().contains("timed out")
                || message.toLowerCase().contains("timeout");
        if (timeout) {
            error.put("error", "AI Service Timeout");
            error.put("message", "行程生成超时，AI 服务响应较慢，请稍后重试。");
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(error);
        }
        error.put("error", "Internal Server Error");
        error.put("message", message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
