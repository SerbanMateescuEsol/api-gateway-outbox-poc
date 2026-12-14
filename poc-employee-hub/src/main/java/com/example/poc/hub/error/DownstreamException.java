package com.example.poc.hub.error;

import org.springframework.http.HttpStatusCode;

public class DownstreamException extends RuntimeException {

  private final String service;
  private final HttpStatusCode status;

  public DownstreamException(String service, HttpStatusCode status, String message) {
    super(message);
    this.service = service;
    this.status = status;
  }

  public DownstreamException(String service, String message, Throwable cause) {
    super(message, cause);
    this.service = service;
    this.status = null;
  }

  public String getService() {
    return service;
  }

  public HttpStatusCode getStatus() {
    return status;
  }
}
