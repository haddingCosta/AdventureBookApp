package com.adventure.book.repository;

import com.adventure.book.model.ConsequenceEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence repository for consequences associated with section options.
 */
public interface ConsequenceRepository extends JpaRepository<ConsequenceEntity, UUID> {

	/**
	 * Retrieves all consequences belonging to the specified section option.
	 */
	List<ConsequenceEntity> findByOptionId(UUID optionId);
}