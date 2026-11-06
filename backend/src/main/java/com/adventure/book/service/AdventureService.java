package com.adventure.book.service;

import com.adventure.book.dto.AdventureImportDto;
import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.exception.InvalidAdventureStructureException;
import com.adventure.book.exception.InvalidTargetSectionException;
import com.adventure.book.exception.MissingBeginSectionException;
import com.adventure.book.exception.MissingEndSectionException;
import com.adventure.book.exception.SectionWithoutChoicesException;
import com.adventure.book.mapper.AdventureMapper;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.UserProgressEntity;
import com.adventure.book.repository.BookRepository;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.UserProgressRepository;
import com.adventure.book.utils.BookUtilities;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdventureService {

	private final BookSectionRepository bookSectionRepository;
	private final BookUtilities bookUtils;
	private final BookRepository bookRepository;
	private final UserProgressRepository userProgressRepository;
	private final AdventureMapper adventureMapper;
	private final ObjectMapper objectMapper;

	@Transactional(readOnly = true)
	public BookSectionDto getSection(Long bookId, Integer sectionNumber) {
		BookSectionEntity sectionEntity = bookSectionRepository.findByBookIdAndSectionNumber(bookId, sectionNumber)
			.orElseThrow(() -> new RuntimeException("Section not found for book ID " + bookId + " and section number " + sectionNumber));
		return adventureMapper.toSectionDto(sectionEntity);
	}

	@Transactional
	public UserProgressDto getUserProgress(Long userId, Long bookId) {
		UserProgressEntity progressEntity = userProgressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseGet(() -> {
				UserProgressEntity newProgress = new UserProgressEntity(userId, bookId, 1L);
				return userProgressRepository.save(newProgress);
			});
		return adventureMapper.toProgressDto(progressEntity);
	}

	@Transactional
	public UserProgressDto updateProgress(Long userId, Long bookId, Long newSectionId) {
		UserProgressEntity progressEntity = userProgressRepository.findByUserIdAndBookId(userId, bookId)
			.orElseGet(() -> new UserProgressEntity(userId, bookId, newSectionId));

		progressEntity.setCurrentSectionId(newSectionId);
		UserProgressEntity updated = userProgressRepository.save(progressEntity);
		return adventureMapper.toProgressDto(updated);
	}

	/**
	 * Validates if the uploaded file is present and not empty.
	 *
	 * @param file The multipart file to validate
	 */
	private void validateFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			log.warn("Attempted to import an empty or null file.");
			throw new IllegalArgumentException("The uploaded file cannot be null or empty.");
		}
	}

	/**
	 * Processes the uploaded adventure JSON file, maps it via AdventureMapper,
	 * and persists the corresponding entities into the database.
	 *
	 * @param file The uploaded multipart JSON file
	 */
	@Transactional
	public BookResponseDto importAdventure(MultipartFile file) {
		validateFile(file);

		log.info("Processing adventure import from file: '{}' (Size: {} bytes)",
			file.getOriginalFilename(), file.getSize());

		try {
			// 1. Read file content as string
			String jsonContent = new String(file.getBytes());

			// 2. Deserialize JSON into an Import DTO (or parse structure safely)
			AdventureImportDto importDto = objectMapper.readValue(jsonContent, AdventureImportDto.class);
			validateBook(importDto);

			// 3. Use AdventureMapper to convert DTO into JPA Entities
			BookEntity bookEntity = adventureMapper.toBookEntity(importDto);

			// 4. Persist the mapped entities
			BookEntity savedBook = bookUtils.saveBook(bookEntity);

			log.info("Successfully imported and persisted adventure book.");

			return adventureMapper.toBookResponseDto(savedBook);
		} catch (InvalidAdventureStructureException e) {
			throw e; // Known exception is to go as it is
		} catch (Exception e) {
			log.error("Failed to parse or map adventure JSON: {}", e.getMessage(), e);
			throw new RuntimeException("Failed to process and map the adventure JSON structure.", e);
		}
	}

	/**
	 * Validates the structure of the adventure book based on official rules:
	 * - Must have exactly one BEGIN section.
	 * - Must have at least one END section.
	 * - Non-ending sections must contain choices.
	 * - All choice target references (nextSectionNumber) must point to existing sections.
	 */
	private void validateBook(AdventureImportDto book) {
		if (book.sections() == null || book.sections().isEmpty()) {
			//throw new RuntimeException("Book must contain sections.");
			throw new MissingBeginSectionException();
		}

		// 1. Check for exactly one beginning section
		long beginCount = book.sections().stream()
			.filter(s -> "BEGIN".equalsIgnoreCase(s.type()))
			.count();

		if (beginCount != 1) {
			throw new MissingBeginSectionException();
		}

		// 2. Check for at least one ending section
		boolean hasEnd = book.sections().stream()
			.anyMatch(s -> "END".equalsIgnoreCase(s.type()));

		if (!hasEnd) {
			throw new MissingEndSectionException();
		}

		// Collect all valid section numbers and validate that no section has empty content
		Set<Integer> sectionNumbers = new HashSet<>();
		for (AdventureImportDto.SectionImportDto section : book.sections()) {
			if (section.content() == null || section.content().isBlank()) {
				throw new InvalidAdventureStructureException("Section " + section.sectionNumber() + " cannot have empty content.");
			}
			sectionNumbers.add(section.sectionNumber());
		}

		// 3. Validate choices and target references
		for (AdventureImportDto.SectionImportDto section : book.sections()) {
			boolean isEnd = "END".equalsIgnoreCase(section.type());

			if (!isEnd) {
				if (section.choices() == null || section.choices().isEmpty()) {
					//throw new RuntimeException("Non-ending section number " + section.sectionNumber() + " has no choices.");
					throw new SectionWithoutChoicesException(section.sectionNumber());
				}
			}

			if (section.choices() != null) {
				for (AdventureImportDto.ChoiceImportDto choice : section.choices()) {
					if (!sectionNumbers.contains(choice.nextSectionNumber())) {
						throw new InvalidTargetSectionException(choice.nextSectionNumber());
					}
				}
			}
		}
	}


}