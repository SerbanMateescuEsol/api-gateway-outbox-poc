package com.example.poc.hub.audit;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class AuditRecord {
  UUID correlationId;
  AuditEventType eventType;
  /** Inbound hub request (path/body). */
  Object request;
  /** Hub response body returned to the client. */
  Object response;
}
