package com.example.poc.hub.error;

import com.example.poc.hub.web.HubDtos.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DownstreamException.class)
  public ResponseEntity<ErrorResponse> handleDownstream(DownstreamException ex) {
    HttpStatus status =
        ex.getStatus() != null && ex.getStatus().value() == 404
            ? HttpStatus.NOT_FOUND
            : HttpStatus.BAD_GATEWAY;
    return ResponseEntity.status(status)
        .body(ErrorResponse.builder().error("downstream_error").message(ex.getMessage()).build());
  }

  @ExceptionHandler(AuditPublishException.class)
  public ResponseEntity<ErrorResponse> handleAuditPublish(AuditPublishException ex) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
        .body(
            ErrorResponse.builder()
                .error("audit_publish_failed")
                .message(ex.getMessage())
                .build());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    return ResponseEntity.badRequest()
        .body(ErrorResponse.builder().error("validation_error").message(ex.getMessage()).build());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ErrorResponse.builder().error("internal_error").message(ex.getMessage()).build());
  }
}
