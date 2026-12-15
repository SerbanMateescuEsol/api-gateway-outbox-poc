package com.example.poc.hub.error;

public class AuditPublishException extends RuntimeException {

  public AuditPublishException(String message, Throwable cause) {
    super(message, cause);
  }
}
