package com.example.poc.hub.audit;

import com.example.poc.hub.config.HubProperties;
import com.example.poc.hub.error.AuditPublishException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditPublisher {

  private final KafkaTemplate<String, AuditRecord> kafkaTemplate;
  private final HubProperties properties;

  public void publish(AuditRecord record) {
    String topic = properties.getAudit().getTopic();
    try {
      kafkaTemplate
          .send(topic, record.getCorrelationId().toString(), record)
          .get(10, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new AuditPublishException("Interrupted while publishing audit response", e);
    } catch (ExecutionException | TimeoutException e) {
      throw new AuditPublishException("Failed to publish audit response to Kafka", e);
    }
  }
}
