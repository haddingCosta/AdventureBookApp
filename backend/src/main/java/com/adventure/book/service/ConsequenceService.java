package com.adventure.book.service;

import com.adventure.book.dto.ConsequenceDto;
import com.adventure.book.dto.requests.CreateConsequenceRequestDto;
import com.adventure.book.mapper.SectionMapper;
import com.adventure.book.model.ConsequenceEntity;
import com.adventure.book.model.SectionOptionEntity;
import com.adventure.book.repository.ConsequenceRepository;
import com.adventure.book.repository.SectionOptionRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages consequences attached to section options and keeps book publication
 * state consistent when option outcomes change.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsequenceService {

	private final ConsequenceRepository consequenceRepository;
	private final SectionOptionRepository optionRepository;
	private final SectionMapper sectionMapper;
	private final BookPublicationPolicy publicationPolicy;

	/**
	 * Lists all consequences defined for a given section option.
	 */
	public List<ConsequenceDto> findByOptionId(UUID optionId) {
		ensureOptionExists(optionId);
		return consequenceRepository.findByOptionId(optionId).stream()
			.map(sectionMapper::toConsequenceDto)
			.toList();
	}

	/**
	 * Creates a new consequence under the specified option and unpublishes the owning book if needed.
	 */
	@Transactional
	public ConsequenceDto create(UUID optionId, CreateConsequenceRequestDto request) {
		SectionOptionEntity option = getOptionOrThrow(optionId);

		ConsequenceEntity consequence = new ConsequenceEntity();
		consequence.setOption(option);
		consequence.setText(request.text());
		consequence.setValue(request.value());
		consequence.setType(request.type());

		ConsequenceEntity savedConsequence = consequenceRepository.save(consequence);
		option.getConsequences().add(savedConsequence);
		unpublishParentBook(option);
		return sectionMapper.toConsequenceDto(savedConsequence);
	}

	/**
	 * Deletes an existing consequence by ID and unpublishes the owning book if needed.
	 */
	@Transactional
	public void delete(UUID consequenceId) {
		ConsequenceEntity consequence = consequenceRepository.findById(consequenceId)
			.orElseThrow(() -> new NoSuchElementException("Consequence not found: " + consequenceId));

		SectionOptionEntity option = consequence.getOption();
		if (option != null && option.getConsequences() != null) {
			option.getConsequences().remove(consequence);
		}
		consequenceRepository.delete(consequence);
		unpublishParentBook(option);
	}

	private void unpublishParentBook(SectionOptionEntity option) {
		if (option != null && option.getSection() != null && option.getSection().getBook() != null) {
			publicationPolicy.unpublishOnContentChange(option.getSection().getBook());
		}
	}

	private void ensureOptionExists(UUID optionId) {
		if (!optionRepository.existsById(optionId)) {
			throw new NoSuchElementException("Section option not found: " + optionId);
		}
	}

	private SectionOptionEntity getOptionOrThrow(UUID optionId) {
		return optionRepository.findById(optionId)
			.orElseThrow(() -> new NoSuchElementException("Section option not found: " + optionId));
	}
}