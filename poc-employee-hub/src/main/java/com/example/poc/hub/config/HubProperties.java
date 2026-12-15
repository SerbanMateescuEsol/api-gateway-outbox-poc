package com.example.poc.hub.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "hub")
public class HubProperties {

  private final Services services = new Services();
  private final Audit audit = new Audit();

  @Getter
  @Setter
  public static class Services {
    private String humanResourcesBaseUrl = "http://localhost:8081";
    private String projectManagementBaseUrl = "http://localhost:8082";
    private String employeeLeavesBaseUrl = "http://localhost:8083";
  }

  @Getter
  @Setter
  public static class Audit {
    private String topic = "hub.audit.responses";
  }
}
