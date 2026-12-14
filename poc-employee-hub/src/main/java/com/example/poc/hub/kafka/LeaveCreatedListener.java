package com.example.poc.hub.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes Debezium CDC for {@code public.outbox}. Connector uses ExtractNewRecordState, so the
 * Kafka value is the flat outbox row (not the full before/after envelope).
 */
@Component
@RequiredArgsConstructor
public class LeaveCreatedListener {

  private static final Logger log = LoggerFactory.getLogger(LeaveCreatedListener.class);

  private final LeaveConfirmationRegistry registry;
  private final ObjectMapper objectMapper;

  @KafkaListener(topics = "${hub.leave-confirmation.topic}", groupId = "poc-employee-hub")
  public void onMessage(String message) {
    try {
      JsonNode root = objectMapper.readTree(message);
      JsonNode row = root.has("after") && !root.get("after").isNull() ? root.get("after") : root;

      String eventType = text(row, "event_type");
      if (!"LeaveCreated".equals(eventType)) {
        return;
      }
      String correlation = text(row, "correlation_id");
      if (correlation == null || correlation.isBlank()) {
        return;
      }
      UUID correlationId = UUID.fromString(correlation);
      String payload = text(row, "payload");
      log.info("LeaveCreated observed for correlationId={}", correlationId);
      registry.complete(correlationId, payload != null ? payload : message);
    } catch (Exception e) {
      log.warn("Failed to parse outbox CDC message: {}", e.getMessage());
    }
  }

  private static String text(JsonNode node, String field) {
    JsonNode value = node.get(field);
    return value == null || value.isNull() ? null : value.asText();
  }
}
