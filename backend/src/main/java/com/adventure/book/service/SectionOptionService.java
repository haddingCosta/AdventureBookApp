package com.adventure.book.service;

import com.adventure.book.dto.SectionOptionDto;
import com.adventure.book.dto.requests.UpdateOptionRequestDto;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.BookSectionRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages updates and removal of section navigation and action options while
 * preserving ownership boundaries and book publication state.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SectionOptionService {

	private final SectionOptionRepository optionRepository;
	private final BookSectionRepository sectionRepository;
	private final SectionMapper sectionMapper;
	private final BookPublicationPolicy publicationPolicy;

	/**
	 * Updates option metadata and target section within the same book.
	 */
	@Transactional
	public SectionOptionDto update(UUID bookId, UUID optionId, UpdateOptionRequestDto request) {
		SectionOptionEntity option = getOptionInBookOrThrow(bookId, optionId);
		BookSectionEntity nextSection = resolveTargetSection(bookId, request.nextSectionId());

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
		SectionOptionEntity option = getOptionInBookOrThrow(bookId, optionId);
		BookSectionEntity section = option.getSection();
		if (section != null && section.getOptions() != null) {
			section.getOptions().remove(option);
		}
		optionRepository.delete(option);
		unpublishParentBook(section);
	}

	private void unpublishParentBook(BookSectionEntity section) {
		if (section != null && section.getBook() != null) {
			publicationPolicy.unpublishOnContentChange(section.getBook());
		}
	}

	private SectionOptionEntity getOptionInBookOrThrow(UUID bookId, UUID optionId) {
		SectionOptionEntity option = optionRepository.findById(optionId)
			.orElseThrow(() -> new NoSuchElementException("Section option not found: " + optionId));

		UUID ownerBookId = option.getSection() != null && option.getSection().getBook() != null
			? option.getSection().getBook().getId()
			: null;
		if (!bookId.equals(ownerBookId)) {
			throw new IllegalArgumentException("Section option does not belong to the specified book.");
		}
		return option;
	}

	private BookSectionEntity resolveTargetSection(UUID bookId, UUID nextSectionId) {
		if (nextSectionId == null) {
			return null;
		}
		return sectionRepository.findById(nextSectionId)
			.filter(target -> target.getBook() != null && bookId.equals(target.getBook().getId()))
			.orElseThrow(() -> new IllegalArgumentException("Invalid nextSectionId: " + nextSectionId));
	}
}