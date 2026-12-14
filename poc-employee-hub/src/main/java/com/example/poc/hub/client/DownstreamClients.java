package com.example.poc.hub.client;

import com.example.poc.hub.client.DownstreamDtos.CreateLeaveRequest;
import com.example.poc.hub.client.DownstreamDtos.HrEmployee;
import com.example.poc.hub.client.DownstreamDtos.LeaveResponse;
import com.example.poc.hub.client.DownstreamDtos.PmProjects;
import com.example.poc.hub.config.HubProperties;
import com.example.poc.hub.error.DownstreamException;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class DownstreamClients {

  private final RestClient hrClient;
  private final RestClient pmClient;
  private final RestClient leavesClient;

  public DownstreamClients(HubProperties properties) {
    this.hrClient = RestClient.create(properties.getServices().getHumanResourcesBaseUrl());
    this.pmClient = RestClient.create(properties.getServices().getProjectManagementBaseUrl());
    this.leavesClient = RestClient.create(properties.getServices().getEmployeeLeavesBaseUrl());
  }

  public HrEmployee getEmployee(UUID employeeId) {
    return get(hrClient, "human-resources", "/employees/" + employeeId, HrEmployee.class);
  }

  public PmProjects getProjects(UUID employeeId) {
    return get(
        pmClient, "project-management", "/employees/" + employeeId + "/projects", PmProjects.class);
  }

  public LeaveResponse createLeave(CreateLeaveRequest request) {
    try {
      return leavesClient
          .post()
          .uri("/leaves")
          .body(request)
          .retrieve()
          .body(LeaveResponse.class);
    } catch (RestClientResponseException e) {
      throw new DownstreamException(
          "employee-leaves",
          e.getStatusCode(),
          "employee-leaves returned "
              + e.getStatusCode().value()
              + ": "
              + e.getResponseBodyAsString());
    } catch (RestClientException e) {
      throw new DownstreamException("employee-leaves", "employee-leaves call failed", e);
    }
  }

  private <T> T get(RestClient client, String service, String path, Class<T> type) {
    try {
      return client.get().uri(path).retrieve().body(type);
    } catch (RestClientResponseException e) {
      throw new DownstreamException(
          service,
          e.getStatusCode(),
          service + " returned " + e.getStatusCode().value() + ": " + e.getResponseBodyAsString());
    } catch (RestClientException e) {
      throw new DownstreamException(service, service + " call failed", e);
    }
  }
}
