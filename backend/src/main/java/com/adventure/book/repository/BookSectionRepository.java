package com.adventure.book.repository;

import com.adventure.book.model.BookSectionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for BookSectionEntity data access.
 */
@Repository
public interface BookSectionRepository extends JpaRepository<BookSectionEntity, Long> {

	/**
	 * Retrieves sections belonging to a specific book with pagination.
	 *
	 * @param bookId the book ID
	 * @param pageable pagination parameters
	 * @return a page of book section entities
	 */
	Page<BookSectionEntity> findByBookId(Long bookId, Pageable pageable);

	/**
	 * Finds a specific section by book ID and section number.
	 *
	 * @param bookId the book ID
	 * @param sectionNumber the section number
	 * @return an optional containing the section entity
	 */
	Optional<BookSectionEntity> findByBookIdAndSectionNumber(Long bookId, Integer sectionNumber);

	/**
	 * Finds the first section of a given type (e.g. BEGIN) ordered by section number.
	 */
	Optional<BookSectionEntity> findFirstByBookIdAndTypeOrderBySectionNumberAsc(Long bookId, String type);

	/**
	 * Fallback to find the lowest-numbered section of a book.
	 */
	Optional<BookSectionEntity> findFirstByBookIdOrderBySectionNumberAsc(Long bookId);
}