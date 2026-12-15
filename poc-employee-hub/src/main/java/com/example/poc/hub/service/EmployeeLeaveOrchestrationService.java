package com.example.poc.hub.service;

import com.example.poc.hub.client.DownstreamClients;
import com.example.poc.hub.client.DownstreamDtos.CreateLeaveRequest;
import com.example.poc.hub.client.DownstreamDtos.HrEmployee;
import com.example.poc.hub.client.DownstreamDtos.LeaveResponse;
import com.example.poc.hub.client.DownstreamDtos.PmProjects;
import com.example.poc.hub.web.HubDtos.CreateEmployeeLeaveRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeLeaveOrchestrationService {

  private final DownstreamClients clients;

  public LeaveResponse createLeave(CreateEmployeeLeaveRequest request) {
    HrEmployee hr = clients.getEmployee(request.getEmployeeId());
    PmProjects pm = clients.getProjects(request.getEmployeeId());

    return clients.createLeave(
        CreateLeaveRequest.builder()
            .employeeId(request.getEmployeeId())
            .firstName(hr.getFirstName())
            .lastName(hr.getLastName())
            .projects(pm.getProjects())
            .leaveStartDate(request.getLeaveStartDate())
            .leaveEndDate(request.getLeaveEndDate())
            .build());
  }
}
