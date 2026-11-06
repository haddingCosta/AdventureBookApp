package com.adventure.book.repository;

import com.adventure.book.model.SectionChoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for SectionChoiceEntity data access.
 */
@Repository
public interface SectionChoiceRepository extends JpaRepository<SectionChoiceEntity, Long> {

	/**
	 * Retrieves all choices associated with a specific section ID.
	 *
	 * @param sectionId the section ID
	 * @return list of section choice entities
	 */
	List<SectionChoiceEntity> findBySectionId(Long sectionId);
}