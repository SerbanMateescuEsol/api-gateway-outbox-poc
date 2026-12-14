package com.example.poc.hub.service;

import com.example.poc.hub.client.DownstreamClients;
import com.example.poc.hub.client.DownstreamDtos.CreateLeaveRequest;
import com.example.poc.hub.client.DownstreamDtos.HrEmployee;
import com.example.poc.hub.client.DownstreamDtos.LeaveResponse;
import com.example.poc.hub.client.DownstreamDtos.PmProjects;
import com.example.poc.hub.config.HubProperties;
import com.example.poc.hub.error.ConfirmationTimeoutException;
import com.example.poc.hub.kafka.LeaveConfirmationRegistry;
import com.example.poc.hub.web.HubDtos.CreateEmployeeLeaveRequest;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeLeaveOrchestrationService {

  private static final Logger log = LoggerFactory.getLogger(EmployeeLeaveOrchestrationService.class);

  private final DownstreamClients clients;
  private final LeaveConfirmationRegistry confirmationRegistry;
  private final HubProperties properties;

  public LeaveResponse createLeave(CreateEmployeeLeaveRequest request) {
    HrEmployee hr = clients.getEmployee(request.getEmployeeId());
    PmProjects pm = clients.getProjects(request.getEmployeeId());

    UUID correlationId = UUID.randomUUID();
    confirmationRegistry.register(correlationId);

    LeaveResponse leaveResponse;
    try {
      leaveResponse =
          clients.createLeave(
              CreateLeaveRequest.builder()
                  .employeeId(request.getEmployeeId())
                  .firstName(hr.getFirstName())
                  .lastName(hr.getLastName())
                  .projects(pm.getProjects())
                  .leaveStartDate(request.getLeaveStartDate())
                  .leaveEndDate(request.getLeaveEndDate())
                  .correlationId(correlationId)
                  .build());
    } catch (RuntimeException e) {
      confirmationRegistry.cancel(correlationId);
      throw e;
    }

    long timeoutMillis = properties.getLeaveConfirmation().getTimeout().toMillis();
    try {
      String payload = confirmationRegistry.await(correlationId, timeoutMillis);
      log.info(
          "Leave confirmed via Kafka outbox CDC correlationId={} payloadLength={}",
          correlationId,
          payload != null ? payload.length() : 0);
      return leaveResponse;
    } catch (TimeoutException e) {
      throw new ConfirmationTimeoutException(correlationId, timeoutMillis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while waiting for LeaveCreated confirmation", e);
    }
  }
}
