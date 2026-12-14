package com.example.poc.leaves.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

public final class LeaveDtos {

  private LeaveDtos() {}

  @Value
  @Builder
  @Jacksonized
  public static class ProjectDto {
    @NotBlank String id;
    @NotBlank String name;
  }

  @Value
  @Builder
  @Jacksonized
  public static class CreateLeaveRequest {
    @NotNull UUID employeeId;
    @NotBlank String firstName;
    @NotBlank String lastName;
    @NotEmpty List<ProjectDto> projects;
    @NotNull LocalDate leaveStartDate;
    @NotNull LocalDate leaveEndDate;
    @NotNull UUID correlationId;
  }

  @Value
  @Builder
  @Jacksonized
  public static class LeaveResponse {
    UUID id;
    UUID employeeId;
    String firstName;
    String lastName;
    List<ProjectDto> projects;
    LocalDate leaveStartDate;
    LocalDate leaveEndDate;
    UUID correlationId;
    Instant createdAt;
  }
}
