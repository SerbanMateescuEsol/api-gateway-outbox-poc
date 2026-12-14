package com.example.poc.hub.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

public final class DownstreamDtos {

  private DownstreamDtos() {}

  @Value
  @Builder
  @Jacksonized
  public static class HrEmployee {
    UUID id;
    String firstName;
    String lastName;
    BigDecimal salary;
    LocalDate dateOfBirth;
  }

  @Value
  @Builder
  @Jacksonized
  public static class ProjectDto {
    String id;
    String name;
  }

  @Value
  @Builder
  @Jacksonized
  public static class PmProjects {
    UUID employeeId;
    List<ProjectDto> projects;
  }

  @Value
  @Builder
  @Jacksonized
  public static class CreateLeaveRequest {
    UUID employeeId;
    String firstName;
    String lastName;
    List<ProjectDto> projects;
    LocalDate leaveStartDate;
    LocalDate leaveEndDate;
    UUID correlationId;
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
