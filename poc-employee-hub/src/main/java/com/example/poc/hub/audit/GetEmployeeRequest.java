package com.example.poc.hub.audit;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class GetEmployeeRequest {
  UUID employeeId;
}
