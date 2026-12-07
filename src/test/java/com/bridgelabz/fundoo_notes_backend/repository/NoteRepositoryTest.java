package com.bridgelabz.fundoo_notes_backend.repository;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the NoteRepository Spring Data declaration and query signatures.
 * Verifies note ownership and active/title filter methods remain available.
 */
class NoteRepositoryTest {
    // Confirms Spring recognizes the interface as a repository.
    @Test void interfaceIsMarkedAsRepository() { assertNotNull(NoteRepository.class.getAnnotation(Repository.class)); }
    // Confirms the repository extends Spring Data JPA.
    @Test void extendsJpaRepository() { assertTrue(JpaRepository.class.isAssignableFrom(NoteRepository.class)); }
    // Confirms the repository uses Note as its entity type.
    @Test void repositoryUsesNoteEntity() { ParameterizedType type = (ParameterizedType) NoteRepository.class.getGenericInterfaces()[0]; assertEquals(Note.class, type.getActualTypeArguments()[0]); }
    // Confirms the owner lookup returns a list of notes.
    @Test void ownerLookupReturnsNotes() throws NoSuchMethodException { assertEquals(List.class, NoteRepository.class.getMethod("findByUserId", Long.class).getReturnType()); }
    // Confirms the active note filter is declared.
    @Test void declaresActiveNoteFilter() { assertDoesNotThrow(() -> NoteRepository.class.getMethod("findByUserIdAndArchivedFalseAndTrashedFalse", Long.class)); }
    // Confirms the title search accepts an owner and keyword.
    @Test void titleSearchAcceptsOwnerAndKeyword() throws NoSuchMethodException { var method = NoteRepository.class.getMethod("findByUserIdAndTitleContainingIgnoreCase", Long.class, String.class); assertEquals(List.class, method.getReturnType()); }
}
