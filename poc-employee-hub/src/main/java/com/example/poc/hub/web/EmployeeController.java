package com.example.poc.hub.web;

import com.example.poc.hub.service.EmployeeAggregationService;
import com.example.poc.hub.web.HubDtos.EmployeeAggregateResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

  private final EmployeeAggregationService aggregationService;

  @GetMapping("/{id}")
  public EmployeeAggregateResponse getEmployee(@PathVariable UUID id) {
    return aggregationService.getEmployee(id);
  }
}
