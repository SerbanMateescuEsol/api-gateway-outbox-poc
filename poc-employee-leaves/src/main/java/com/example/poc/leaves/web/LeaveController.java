package com.example.poc.leaves.web;

import com.example.poc.leaves.service.LeaveService;
import com.example.poc.leaves.web.LeaveDtos.CreateLeaveRequest;
import com.example.poc.leaves.web.LeaveDtos.LeaveResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/leaves")
@RequiredArgsConstructor
public class LeaveController {

  private final LeaveService leaveService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LeaveResponse create(@Valid @RequestBody CreateLeaveRequest request) {
    return leaveService.create(request);
  }

  @GetMapping("/{id}")
  public LeaveResponse get(@PathVariable UUID id) {
    return leaveService.get(id);
  }
}
