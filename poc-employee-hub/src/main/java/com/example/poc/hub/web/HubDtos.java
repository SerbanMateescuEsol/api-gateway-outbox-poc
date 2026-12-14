package com.example.poc.hub.web;

import com.example.poc.hub.client.DownstreamDtos.ProjectDto;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

public final class HubDtos {

  private HubDtos() {}

  @Value
  @Builder
  @Jacksonized
  public static class EmployeeAggregateResponse {
    UUID id;
    String firstName;
    String lastName;
    BigDecimal salary;
    LocalDate dateOfBirth;
    List<ProjectDto> projects;
  }

  @Value
  @Builder
  @Jacksonized
  public static class CreateEmployeeLeaveRequest {
    @NotNull UUID employeeId;
    @NotNull LocalDate leaveStartDate;
    @NotNull LocalDate leaveEndDate;
  }

  @Value
  @Builder
  @Jacksonized
  public static class ErrorResponse {
    String error;
    String message;
  }
}
