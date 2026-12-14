package com.example.poc.hub.web;

import com.example.poc.hub.client.DownstreamDtos.LeaveResponse;
import com.example.poc.hub.service.EmployeeLeaveOrchestrationService;
import com.example.poc.hub.web.HubDtos.CreateEmployeeLeaveRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employee-leaves")
@RequiredArgsConstructor
public class EmployeeLeaveController {

  private final EmployeeLeaveOrchestrationService leaveOrchestrationService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LeaveResponse create(@Valid @RequestBody CreateEmployeeLeaveRequest request) {
    return leaveOrchestrationService.createLeave(request);
  }
}
