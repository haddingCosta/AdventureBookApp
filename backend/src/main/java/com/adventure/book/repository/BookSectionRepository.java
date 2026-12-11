package com.adventure.book.repository;

import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookSectionRepository extends JpaRepository<BookSectionEntity, UUID> {

	Page<BookSectionEntity> findByBookIdOrderByNumberAsc(UUID bookId, Pageable pageable);

	Optional<BookSectionEntity> findByBookIdAndNumber(UUID bookId, Integer number);

	@EntityGraph(attributePaths = {"options"})
	@Query("SELECT s FROM BookSectionEntity s WHERE s.id = :id")
	Optional<BookSectionEntity> findWithOptionsById(@Param("id") UUID id);

	@EntityGraph(attributePaths = {"options"})
	Optional<BookSectionEntity> findFirstByBookOrderByNumberAsc(BookEntity book);

	Optional<BookSectionEntity> findByIdAndBookId(UUID id, UUID bookId);

	boolean existsByBookIdAndNumberAndIdNot(UUID bookId, Integer number, UUID id);
}