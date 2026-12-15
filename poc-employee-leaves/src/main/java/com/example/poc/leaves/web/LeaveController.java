package com.example.poc.leaves.web;

import com.example.poc.leaves.web.LeaveDtos.CreateLeaveRequest;
import com.example.poc.leaves.web.LeaveDtos.LeaveResponse;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/leaves")
public class LeaveController {

  private final Map<UUID, LeaveResponse> leaves = new ConcurrentHashMap<>();

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LeaveResponse create(@Valid @RequestBody CreateLeaveRequest request) {
    if (request.getLeaveEndDate().isBefore(request.getLeaveStartDate())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "leaveEndDate must be on or after leaveStartDate");
    }

    LeaveResponse leave =
        LeaveResponse.builder()
            .id(UUID.randomUUID())
            .employeeId(request.getEmployeeId())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .projects(request.getProjects())
            .leaveStartDate(request.getLeaveStartDate())
            .leaveEndDate(request.getLeaveEndDate())
            .createdAt(Instant.now())
            .build();
    leaves.put(leave.getId(), leave);
    return leave;
  }

  @GetMapping("/{id}")
  public LeaveResponse get(@PathVariable UUID id) {
    LeaveResponse leave = leaves.get(id);
    if (leave == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave not found: " + id);
    }
    return leave;
  }
}
