package com.example.poc.pm;

import java.util.List;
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
public class ProjectController {

  public static final UUID SEED_EMPLOYEE_ID =
      UUID.fromString("11111111-1111-1111-1111-111111111111");
  public static final UUID SEED_EMPLOYEE_ID_2 =
      UUID.fromString("22222222-2222-2222-2222-222222222222");

  private final Map<UUID, EmployeeProjectsResponse> projectsByEmployee = seedProjects();

  @GetMapping("/{id}/projects")
  public EmployeeProjectsResponse getProjects(@PathVariable UUID id) {
    EmployeeProjectsResponse projects = projectsByEmployee.get(id);
    if (projects == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id);
    }
    return projects;
  }

  private static Map<UUID, EmployeeProjectsResponse> seedProjects() {
    Map<UUID, EmployeeProjectsResponse> seed = new ConcurrentHashMap<>();
    seed.put(
        SEED_EMPLOYEE_ID,
        EmployeeProjectsResponse.builder()
            .employeeId(SEED_EMPLOYEE_ID)
            .projects(
                List.of(
                    ProjectDto.builder().id("PRJ-100").name("Platform Foundations").build(),
                    ProjectDto.builder().id("PRJ-210").name("Analytics Hub").build()))
            .build());
    seed.put(
        SEED_EMPLOYEE_ID_2,
        EmployeeProjectsResponse.builder()
            .employeeId(SEED_EMPLOYEE_ID_2)
            .projects(List.of(ProjectDto.builder().id("PRJ-300").name("Cryptography Lab").build()))
            .build());
    return seed;
  }
}
