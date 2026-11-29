package com.bridgelabz.fundoo_notes_backend.repository;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Provides Spring Data JPA operations for persisting and querying notes.
 * Supports lookup of notes belonging to a specific user and note state filters.
 */

// UC8: Create Note Entity and NoteRepository
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // Finds every note owned by the supplied user ID.
    List<Note> findByUserId(Long userId);

    // Finds active, non-archived and non-trashed notes for a user.
    List<Note> findByUserIdAndArchivedFalseAndTrashedFalse(Long userId);

    // Finds a user's notes whose titles contain the keyword, ignoring case.
    List<Note> findByUserIdAndTitleContainingIgnoreCase(Long userId, String keyword);
}
