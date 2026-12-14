package com.example.poc.hub.error;

import java.util.UUID;

public class ConfirmationTimeoutException extends RuntimeException {

  private final UUID correlationId;

  public ConfirmationTimeoutException(UUID correlationId, long timeoutMillis) {
    super(
        "LeaveCreated confirmation not received within "
            + timeoutMillis
            + "ms for correlationId="
            + correlationId);
    this.correlationId = correlationId;
  }

  public UUID getCorrelationId() {
    return correlationId;
  }
}
