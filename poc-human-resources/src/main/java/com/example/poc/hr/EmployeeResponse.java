package com.example.poc.hr;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class EmployeeResponse {
  UUID id;
  String firstName;
  String lastName;
  BigDecimal salary;
  LocalDate dateOfBirth;
}
