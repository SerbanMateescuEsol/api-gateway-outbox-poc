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
    HttpStatus status;
    if (ex.getStatus() != null && ex.getStatus().value() == 404) {
      status = HttpStatus.NOT_FOUND;
    } else if (ex.getStatus() != null && ex.getStatus().is4xxClientError()) {
      status = HttpStatus.BAD_GATEWAY;
    } else {
      status = HttpStatus.BAD_GATEWAY;
    }
    return ResponseEntity.status(status)
        .body(ErrorResponse.builder().error("downstream_error").message(ex.getMessage()).build());
  }

  @ExceptionHandler(ConfirmationTimeoutException.class)
  public ResponseEntity<ErrorResponse> handleTimeout(ConfirmationTimeoutException ex) {
    return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
        .body(
            ErrorResponse.builder()
                .error("confirmation_timeout")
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
