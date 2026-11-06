package com.adventure.book.repository;

import com.adventure.book.model.BookEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for BookEntity data access with pagination support.
 */
@Repository
public interface BookRepository extends JpaRepository<BookEntity, Long> {

	/**
	 * Retrieves a paginated list of published books.
	 *
	 * @ pagination and sorting information
	 * @return a page of published book entities
	 */
	Page<BookEntity> findByIsPublishedTrue(Pageable pageable);
}