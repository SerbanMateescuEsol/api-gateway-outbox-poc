package com.example.poc.hub.service;

import com.example.poc.hub.audit.AuditEventType;
import com.example.poc.hub.audit.AuditPublisher;
import com.example.poc.hub.audit.AuditRecord;
import com.example.poc.hub.audit.GetEmployeeRequest;
import com.example.poc.hub.client.DownstreamDtos.LeaveResponse;
import com.example.poc.hub.web.HubDtos.CreateEmployeeLeaveRequest;
import com.example.poc.hub.web.HubDtos.EmployeeAggregateResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Call downstream first, then publish request + response to Kafka for audit (wait for broker ack)
 * before returning to the client.
 */
@Service
@RequiredArgsConstructor
public class AuditedGatewayService {

  private final AuditPublisher publisher;
  private final EmployeeAggregationService aggregationService;
  private final EmployeeLeaveOrchestrationService leaveOrchestrationService;

  public EmployeeAggregateResponse getEmployee(UUID employeeId) {
    GetEmployeeRequest request = GetEmployeeRequest.builder().employeeId(employeeId).build();
    EmployeeAggregateResponse response = aggregationService.getEmployee(employeeId);
    publisher.publish(
        AuditRecord.builder()
            .correlationId(UUID.randomUUID())
            .eventType(AuditEventType.EMPLOYEE_RETRIEVED)
            .request(request)
            .response(response)
            .build());
    return response;
  }

  public LeaveResponse createLeave(CreateEmployeeLeaveRequest request) {
    LeaveResponse response = leaveOrchestrationService.createLeave(request);
    publisher.publish(
        AuditRecord.builder()
            .correlationId(UUID.randomUUID())
            .eventType(AuditEventType.LEAVE_CREATED)
            .request(request)
            .response(response)
            .build());
    return response;
  }
}
