package com.example.poc.hub.service;

import com.example.poc.hub.client.DownstreamClients;
import com.example.poc.hub.client.DownstreamDtos.HrEmployee;
import com.example.poc.hub.client.DownstreamDtos.PmProjects;
import com.example.poc.hub.web.HubDtos.EmployeeAggregateResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeAggregationService {

  private final DownstreamClients clients;

  public EmployeeAggregateResponse getEmployee(UUID employeeId) {
    HrEmployee hr = clients.getEmployee(employeeId);
    PmProjects pm = clients.getProjects(employeeId);
    return EmployeeAggregateResponse.builder()
        .id(hr.getId())
        .firstName(hr.getFirstName())
        .lastName(hr.getLastName())
        .salary(hr.getSalary())
        .dateOfBirth(hr.getDateOfBirth())
        .projects(pm.getProjects())
        .build();
  }
}
