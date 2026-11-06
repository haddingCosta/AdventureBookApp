package com.adventure.book.mapper;

import com.adventure.book.dto.AdventureImportDto;
import com.adventure.book.dto.BookResponseDto;
import com.adventure.book.dto.BookSectionDto;
import com.adventure.book.dto.UserProgressDto;
import com.adventure.book.model.BookEntity;
import com.adventure.book.model.BookSectionEntity;
import com.adventure.book.model.SectionChoiceEntity;
import com.adventure.book.model.UserProgressEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface AdventureMapper {

	/**
	 * Maps a BookSectionEntity domain model to a BookSectionDto.
	 *
	 * @param sectionEntity The book section entity
	 * @return The corresponding section DTO
	 */
	BookSectionDto toSectionDto(BookSectionEntity sectionEntity);

	/**
	 * Maps a UserProgressEntity domain model to a UserProgressDto.
	 *
	 * @param progressEntity The user progress entity
	 * @return The corresponding progress DTO
	 */
	UserProgressDto toProgressDto(UserProgressEntity progressEntity);

	/**
	 * Maps the adventure import DTO to the root BookEntity.
	 *
	 * @param importDto The adventure import contract
	 * @return The populated BookEntity aggregate root
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "isPublished", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "sections", source = "sections")
	BookEntity toBookEntity(AdventureImportDto importDto);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "book", ignore = true)
	@Mapping(target = "sectionNumber", expression = "java(sectionDto.sectionNumber())") // MapStruct automatically invokes the sectionNumber() method of the record
	@Mapping(target = "choices", source = "choices")
	BookSectionEntity toSectionEntity(AdventureImportDto.SectionImportDto sectionDto);

	/**
	 * Maps a choice import DTO to a ChoiceEntity.
	 *
	 * @param choiceDto The choice import DTO
	 * @return The populated ChoiceEntity
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "section", ignore = true)
	@Mapping(target = "choiceText", source = "text") // Added to match DTO 'text' with Entity 'choiceText'
	SectionChoiceEntity toChoiceEntity(AdventureImportDto.ChoiceImportDto choiceDto);

	/**
	 * Maps a BookEntity domain model to a BookResponseDto.
	 *
	 * @param bookEntity The book entity
	 * @return The corresponding response DTO
	 */
	BookResponseDto toBookResponseDto(BookEntity bookEntity);
}