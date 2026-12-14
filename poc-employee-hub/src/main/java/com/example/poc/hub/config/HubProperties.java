package com.example.poc.hub.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "hub")
public class HubProperties {

  private final Services services = new Services();
  private final LeaveConfirmation leaveConfirmation = new LeaveConfirmation();

  @Getter
  @Setter
  public static class Services {
    private String humanResourcesBaseUrl = "http://localhost:8081";
    private String projectManagementBaseUrl = "http://localhost:8082";
    private String employeeLeavesBaseUrl = "http://localhost:8083";
  }

  @Getter
  @Setter
  public static class LeaveConfirmation {
    private Duration timeout = Duration.ofSeconds(5);
    private String topic = "leave.public.outbox";
  }
}
