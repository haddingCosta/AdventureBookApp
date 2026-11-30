package com.adventure.book.service;

import com.adventure.book.dto.MakeChoiceRequestDto;
import com.adventure.book.dto.PlaySectionResponseDto;
import com.adventure.book.model.*;
import com.adventure.book.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdventureGameplayServiceTest {

	@Mock private BookRepository bookRepository;
	@Mock private BookSectionRepository sectionRepository;
	@Mock private SectionChoiceRepository choiceRepository;
	@Mock private UserProgressRepository progressRepository;
	@Mock private UserRepository userRepository;

	@InjectMocks
	private AdventureGameplayService gameplayService;

	private BookEntity sampleBook;
	private BookSectionEntity beginSection;
	private BookSectionEntity endSection;
	private UserEntity sampleUser;

	@BeforeEach
	void setUp() {
		sampleUser = new UserEntity("player1", "player1@test.com");
		sampleUser.setId(1L);

		sampleBook = new BookEntity("The Prisoner", "Dark cell", "Daniel El Fuego", true);
		sampleBook.setId(10L);

		beginSection = new BookSectionEntity();
		beginSection.setId(100L);
		beginSection.setBook(sampleBook);
		beginSection.setSectionNumber(1);
		beginSection.setType("BEGIN");
		beginSection.setContent("You wake up in a dark prison cell.");

		endSection = new BookSectionEntity();
		endSection.setId(200L);
		endSection.setBook(sampleBook);
		endSection.setSectionNumber(20);
		endSection.setType("END");
		endSection.setContent("You escaped!");
	}

	@Test
	void startOrResumeAdventure_NewGame_StartsWith10HpAndBeginSection() {
		when(bookRepository.findById(10L)).thenReturn(Optional.of(sampleBook));
		when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sampleUser));
		when(progressRepository.findByUserIdAndBookId(1L, 10L)).thenReturn(Optional.empty());
		when(sectionRepository.findFirstByBookIdAndTypeOrderBySectionNumberAsc(10L, "BEGIN"))
			.thenReturn(Optional.of(beginSection));
		when(progressRepository.save(any(UserProgressEntity.class))).thenAnswer(inv -> {
			UserProgressEntity p = inv.getArgument(0);
			p.setId(50L);
			return p;
		});
		when(sectionRepository.findById(100L)).thenReturn(Optional.of(beginSection));

		PlaySectionResponseDto response = gameplayService.startOrResumeAdventure(10L, "player1");

		assertEquals(10, response.healthPoints());
		assertEquals(1, response.currentSectionNumber());
		assertFalse(response.completed());
	}

	@Test
	void makeChoice_LethalDamage_EndsGameWithZeroHp() {
		UserProgressEntity progress = new UserProgressEntity(1L, 10L, 100L);
		progress.setId(50L);
		progress.setHealthPoints(6);

		SectionChoiceEntity lethalChoice = new SectionChoiceEntity();
		lethalChoice.setId(300L);
		lethalChoice.setSection(beginSection);
		lethalChoice.setChoiceText("Touch the rusty trap");
		lethalChoice.setNextSectionNumber(20);
		lethalChoice.setConsequenceType("LOSE_HEALTH");
		lethalChoice.setConsequenceValue("6");

		when(bookRepository.findById(10L)).thenReturn(Optional.of(sampleBook));
		when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sampleUser));
		when(progressRepository.findByUserIdAndBookId(1L, 10L)).thenReturn(Optional.of(progress));
		when(sectionRepository.findById(100L)).thenReturn(Optional.of(beginSection));
		when(choiceRepository.findById(300L)).thenReturn(Optional.of(lethalChoice));
		when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		PlaySectionResponseDto response = gameplayService.makeChoice(10L, "player1", new MakeChoiceRequestDto(300L));

		assertEquals(0, response.healthPoints());
		assertTrue(response.completed());
		assertTrue(response.choices().isEmpty());
	}

	@Test
	void makeChoice_ReachingEndSection_CompletesAdventure() {
		UserProgressEntity progress = new UserProgressEntity(1L, 10L, 100L);
		progress.setId(50L);
		progress.setHealthPoints(10);

		SectionChoiceEntity escapeChoice = new SectionChoiceEntity();
		escapeChoice.setId(301L);
		escapeChoice.setSection(beginSection);
		escapeChoice.setChoiceText("Open unlocked gate");
		escapeChoice.setNextSectionNumber(20);

		when(bookRepository.findById(10L)).thenReturn(Optional.of(sampleBook));
		when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sampleUser));
		when(progressRepository.findByUserIdAndBookId(1L, 10L)).thenReturn(Optional.of(progress));
		when(sectionRepository.findById(100L)).thenReturn(Optional.of(beginSection));
		when(choiceRepository.findById(301L)).thenReturn(Optional.of(escapeChoice));
		when(sectionRepository.findByBookIdAndSectionNumber(10L, 20)).thenReturn(Optional.of(endSection));
		when(sectionRepository.findById(200L)).thenReturn(Optional.of(endSection));
		when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		PlaySectionResponseDto response = gameplayService.makeChoice(10L, "player1", new MakeChoiceRequestDto(301L));

		assertEquals(20, response.currentSectionNumber());
		assertEquals("END", response.sectionType());
		assertTrue(response.completed());
	}

	@Test
	void restartAdventure_ResetsSectionAndRestores10Hp() {
		UserProgressEntity progress = new UserProgressEntity(1L, 10L, 200L);
		progress.setId(50L);
		progress.setHealthPoints(0);

		when(bookRepository.findById(10L)).thenReturn(Optional.of(sampleBook));
		when(userRepository.findByUsername("player1")).thenReturn(Optional.of(sampleUser));
		when(sectionRepository.findFirstByBookIdAndTypeOrderBySectionNumberAsc(10L, "BEGIN"))
			.thenReturn(Optional.of(beginSection));
		when(progressRepository.findByUserIdAndBookId(1L, 10L)).thenReturn(Optional.of(progress));
		when(sectionRepository.findById(100L)).thenReturn(Optional.of(beginSection));
		when(progressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		PlaySectionResponseDto response = gameplayService.restartAdventure(10L, "player1");

		assertEquals(10, response.healthPoints());
		assertEquals(1, response.currentSectionNumber());
		assertFalse(response.completed());
	}
}