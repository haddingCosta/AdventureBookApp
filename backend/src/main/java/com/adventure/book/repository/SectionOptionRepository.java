package com.adventure.book.repository;

import com.adventure.book.model.SectionOptionEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SectionOptionRepository extends JpaRepository<SectionOptionEntity, UUID> {

	List<SectionOptionEntity> findBySectionId(UUID sectionId);

	Page<SectionOptionEntity> findBySectionId(UUID sectionId, Pageable pageable);

	@EntityGraph(attributePaths = {"consequences", "nextSection"})
	@Query("SELECT o FROM SectionOptionEntity o WHERE o.id = :id")
	Optional<SectionOptionEntity> findDetailById(@Param("id") UUID id);
}