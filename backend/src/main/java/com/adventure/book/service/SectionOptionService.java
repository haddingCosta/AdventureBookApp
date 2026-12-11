package com.adventure.book.service;

import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.requests.CreateChoiceRequestDto;
import com.adventure.book.dto.requests.UpdateOptionRequestDto;
import com.adventure.book.dto.responses.SectionResponseDto;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages creation, updates, and removal of section navigation and action options
 * while preserving ownership boundaries and book publication state.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SectionOptionService {

	private final SectionOptionRepository optionRepository;
	private final SectionMapper sectionMapper;
	private final BookPublicationPolicy publicationPolicy;
	private final BookResourceLookup resourceLookup;

	/**
	 * Updates option metadata and target section within the same book.
	 */
	@Transactional
	public SectionOptionDto update(UUID bookId, UUID optionId, UpdateOptionRequestDto request) {
		SectionOptionEntity option = resourceLookup.getOptionInBookOrThrow(bookId, optionId);
		BookSectionEntity nextSection = resourceLookup.resolveTargetSection(bookId, request.nextSectionId());

		option.setDescription(request.description());
		option.setType(request.type());
		option.setNextSection(nextSection);

		SectionOptionEntity savedOption = optionRepository.save(option);
		unpublishParentBook(savedOption.getSection());
		return sectionMapper.toOptionDto(savedOption);
	}

	/**
	 * Removes a section option and unpublishes the parent book when content changes.
	 */
	@Transactional
	public void delete(UUID bookId, UUID optionId) {
		SectionOptionEntity option = resourceLookup.getOptionInBookOrThrow(bookId, optionId);
		BookSectionEntity section = option.getSection();
		// Keep the in-memory collection consistent before deleting the entity.
		if (section != null && section.getOptions() != null) {
			section.getOptions().remove(option);
		}
		optionRepository.delete(option);
		unpublishParentBook(section);
	}

	/**
	 * Adds a new option to a section within the specified book and updates publication state.
	 */
	@Transactional
	public SectionResponseDto addOption(UUID bookId, UUID sectionId, CreateChoiceRequestDto request) {
		BookSectionEntity section = resourceLookup.getSectionInBookOrThrow(bookId, sectionId);
		BookSectionEntity nextSection = resourceLookup.resolveTargetSection(bookId, request.nextSectionId());

		SectionOptionEntity savedOption = optionRepository.save(
			sectionMapper.toOptionEntity(request, section, nextSection)
		);
		section.getOptions().add(savedOption);
		publicationPolicy.unpublishOnContentChange(section.getBook());
		return sectionMapper.toSectionResponseDto(section);
	}

	// Guard against null parent references when invalidating book publication state.
	private void unpublishParentBook(BookSectionEntity section) {
		if (section != null && section.getBook() != null) {
			publicationPolicy.unpublishOnContentChange(section.getBook());
		}
	}
}