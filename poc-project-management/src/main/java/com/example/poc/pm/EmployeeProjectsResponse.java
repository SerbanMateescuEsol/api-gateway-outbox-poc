package com.example.poc.pm;

import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class EmployeeProjectsResponse {
  UUID employeeId;
  List<ProjectDto> projects;
}
