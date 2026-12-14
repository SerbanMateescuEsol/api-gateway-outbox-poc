package com.example.poc.leaves.service;

import com.example.poc.leaves.domain.EmployeeLeaveEntity;
import com.example.poc.leaves.domain.OutboxEntity;
import com.example.poc.leaves.repo.EmployeeLeaveRepository;
import com.example.poc.leaves.repo.OutboxRepository;
import com.example.poc.leaves.web.LeaveDtos.CreateLeaveRequest;
import com.example.poc.leaves.web.LeaveDtos.LeaveResponse;
import com.example.poc.leaves.web.LeaveDtos.ProjectDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LeaveService {

  private final EmployeeLeaveRepository leaveRepository;
  private final OutboxRepository outboxRepository;
  private final ObjectMapper objectMapper;

  @Transactional
  public LeaveResponse create(CreateLeaveRequest request) {
    if (request.getLeaveEndDate().isBefore(request.getLeaveStartDate())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "leaveEndDate must be on or after leaveStartDate");
    }

    UUID leaveId = UUID.randomUUID();
    Instant now = Instant.now();
    String projectsJson = writeJson(request.getProjects());

    EmployeeLeaveEntity leave =
        EmployeeLeaveEntity.builder()
            .id(leaveId)
            .employeeId(request.getEmployeeId())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .projectsJson(projectsJson)
            .leaveStartDate(request.getLeaveStartDate())
            .leaveEndDate(request.getLeaveEndDate())
            .correlationId(request.getCorrelationId())
            .createdAt(now)
            .build();
    leaveRepository.save(leave);

    Map<String, Object> eventPayload = new LinkedHashMap<>();
    eventPayload.put("leaveId", leaveId.toString());
    eventPayload.put("employeeId", request.getEmployeeId().toString());
    eventPayload.put("firstName", request.getFirstName());
    eventPayload.put("lastName", request.getLastName());
    eventPayload.put("projects", request.getProjects());
    eventPayload.put("leaveStartDate", request.getLeaveStartDate().toString());
    eventPayload.put("leaveEndDate", request.getLeaveEndDate().toString());
    eventPayload.put("correlationId", request.getCorrelationId().toString());
    eventPayload.put("createdAt", now.toString());

    OutboxEntity outbox =
        OutboxEntity.builder()
            .id(UUID.randomUUID())
            .aggregateType("EmployeeLeave")
            .aggregateId(leaveId)
            .eventType("LeaveCreated")
            .payload(writeJson(eventPayload))
            .correlationId(request.getCorrelationId())
            .createdAt(now)
            .build();
    outboxRepository.save(outbox);

    return toResponse(leave, request.getProjects());
  }

  @Transactional(readOnly = true)
  public LeaveResponse get(UUID id) {
    EmployeeLeaveEntity leave =
        leaveRepository
            .findById(id)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave not found: " + id));
    return toResponse(leave, readProjects(leave.getProjectsJson()));
  }

  private LeaveResponse toResponse(EmployeeLeaveEntity leave, List<ProjectDto> projects) {
    return LeaveResponse.builder()
        .id(leave.getId())
        .employeeId(leave.getEmployeeId())
        .firstName(leave.getFirstName())
        .lastName(leave.getLastName())
        .projects(projects)
        .leaveStartDate(leave.getLeaveStartDate())
        .leaveEndDate(leave.getLeaveEndDate())
        .correlationId(leave.getCorrelationId())
        .createdAt(leave.getCreatedAt())
        .build();
  }

  private String writeJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize JSON", e);
    }
  }

  private List<ProjectDto> readProjects(String json) {
    try {
      return objectMapper.readValue(
          json, objectMapper.getTypeFactory().constructCollectionType(List.class, ProjectDto.class));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to deserialize projects JSON", e);
    }
  }
}
