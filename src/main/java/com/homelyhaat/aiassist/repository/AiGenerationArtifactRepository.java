package com.homelyhaat.aiassist.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homelyhaat.aiassist.entity.AiGenerationArtifact;

public interface AiGenerationArtifactRepository extends JpaRepository<AiGenerationArtifact, UUID> {

    List<AiGenerationArtifact> findByJobIdOrderBySortOrderAsc(UUID jobId);
}
