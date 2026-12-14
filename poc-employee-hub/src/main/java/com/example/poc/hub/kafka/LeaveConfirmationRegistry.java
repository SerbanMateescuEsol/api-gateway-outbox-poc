package com.example.poc.hub.kafka;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.stereotype.Component;

@Component
public class LeaveConfirmationRegistry {

  private final ConcurrentHashMap<UUID, CompletableFuture<String>> pending = new ConcurrentHashMap<>();

  public void register(UUID correlationId) {
    pending.put(correlationId, new CompletableFuture<>());
  }

  public void complete(UUID correlationId, String payload) {
    CompletableFuture<String> future = pending.get(correlationId);
    if (future != null) {
      future.complete(payload);
    }
  }

  public String await(UUID correlationId, long timeoutMillis)
      throws TimeoutException, InterruptedException {
    CompletableFuture<String> future = pending.get(correlationId);
    if (future == null) {
      throw new IllegalStateException("No waiter registered for correlationId=" + correlationId);
    }
    try {
      return future.get(timeoutMillis, TimeUnit.MILLISECONDS);
    } catch (java.util.concurrent.ExecutionException e) {
      throw new IllegalStateException("Confirmation future failed for " + correlationId, e);
    } finally {
      pending.remove(correlationId);
    }
  }

  public void cancel(UUID correlationId) {
    CompletableFuture<String> future = pending.remove(correlationId);
    if (future != null) {
      future.cancel(true);
    }
  }
}
