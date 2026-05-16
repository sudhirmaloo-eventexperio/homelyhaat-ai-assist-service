package com.homelyhaat.aiassist.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homelyhaat.aiassist.entity.ExternalApiAudit;

public interface ExternalApiAuditRepository extends JpaRepository<ExternalApiAudit, UUID> {

    List<ExternalApiAudit> findByJobIdOrderByCreatedAtAsc(UUID jobId);
}
