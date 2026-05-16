package com.homelyhaat.aiassist.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homelyhaat.aiassist.entity.AiGenerationJob;

public interface AiGenerationJobRepository extends JpaRepository<AiGenerationJob, UUID> {

    Optional<AiGenerationJob> findBySellerPersonIdAndIdempotencyKey(UUID sellerPersonId, String idempotencyKey);
}
