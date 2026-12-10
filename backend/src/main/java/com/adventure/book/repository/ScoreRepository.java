package com.adventure.book.repository;

import com.adventure.book.model.ScoreEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreRepository extends JpaRepository<ScoreEntity, UUID> {

	Optional<ScoreEntity> findByUserId(UUID userId);
}