package com.adventure.book.repository

import com.adventure.book.model.ConsequenceEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface ConsequenceRepository : JpaRepository<ConsequenceEntity?, UUID?> {
    fun findByOptionId(optionId: UUID?): List<ConsequenceEntity?>?
}