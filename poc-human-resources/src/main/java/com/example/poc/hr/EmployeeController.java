package com.example.poc.hr;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

  public static final UUID SEED_EMPLOYEE_ID =
      UUID.fromString("11111111-1111-1111-1111-111111111111");
  public static final UUID SEED_EMPLOYEE_ID_2 =
      UUID.fromString("22222222-2222-2222-2222-222222222222");

  private final Map<UUID, EmployeeResponse> employees = seedEmployees();

  @GetMapping("/{id}")
  public EmployeeResponse getEmployee(@PathVariable UUID id) {
    EmployeeResponse employee = employees.get(id);
    if (employee == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id);
    }
    return employee;
  }

  private static Map<UUID, EmployeeResponse> seedEmployees() {
    Map<UUID, EmployeeResponse> seed = new ConcurrentHashMap<>();
    seed.put(
        SEED_EMPLOYEE_ID,
        EmployeeResponse.builder()
            .id(SEED_EMPLOYEE_ID)
            .firstName("Ada")
            .lastName("Lovelace")
            .salary(new BigDecimal("92000.00"))
            .dateOfBirth(LocalDate.of(1815, 12, 10))
            .build());
    seed.put(
        SEED_EMPLOYEE_ID_2,
        EmployeeResponse.builder()
            .id(SEED_EMPLOYEE_ID_2)
            .firstName("Alan")
            .lastName("Turing")
            .salary(new BigDecimal("88000.00"))
            .dateOfBirth(LocalDate.of(1912, 6, 23))
            .build());
    return seed;
  }
}
