package com.adventure.book.repository;

import com.adventure.book.model.BookEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<BookEntity, UUID> {

	Page<BookEntity> findAll(Pageable pageable);


	@EntityGraph(attributePaths = {"sections"})
	@Query("SELECT b FROM BookEntity b WHERE b.id = :id")
	Optional<BookEntity> findWithSectionsById(@Param("id") UUID id);
}