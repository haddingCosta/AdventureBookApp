package com.adventure.book.repository;

import com.adventure.book.model.UserProgressEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProgressRepository extends JpaRepository<UserProgressEntity, UUID> {

	Optional<UserProgressEntity> findByUserIdAndBookId(UUID userId, UUID bookId);

	List<UserProgressEntity> findByUserId(UUID userId);
}