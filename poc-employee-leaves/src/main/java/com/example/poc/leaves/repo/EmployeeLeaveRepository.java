package com.example.poc.leaves.repo;

import com.example.poc.leaves.domain.EmployeeLeaveEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeLeaveRepository extends JpaRepository<EmployeeLeaveEntity, UUID> {}
