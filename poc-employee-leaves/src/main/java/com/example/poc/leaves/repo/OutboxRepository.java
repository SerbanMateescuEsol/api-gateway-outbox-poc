package com.example.poc.leaves.repo;

import com.example.poc.leaves.domain.OutboxEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepository extends JpaRepository<OutboxEntity, UUID> {}
