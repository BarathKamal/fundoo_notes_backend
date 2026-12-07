package com.bridgelabz.fundoo_notes_backend.batch.excel;

import com.bridgelabz.fundoo_notes_backend.entity.Note;
import com.bridgelabz.fundoo_notes_backend.repository.NoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.batch.infrastructure.item.Chunk;
import java.util.List;
import static org.mockito.Mockito.*;

/**
 * Tests persistence and rejection handling for processed Excel rows.
 * Ensures valid notes are saved and invalid rows are skipped.
 */
class NoteExcelWriterTest {
    private final NoteRepository repository = mock(NoteRepository.class);
    private final NoteExcelWriter writer = new NoteExcelWriter(repository);
    // Persists a processed result that contains a valid note.
    @Test void savesValidNote() { Note note=new Note(); writer.write(Chunk.of(new NoteExcelImportResult(1,note,List.of()))); verify(repository).save(note); }
    // Skips a result that contains validation errors.
    @Test void skipsInvalidRow() { writer.write(Chunk.of(new NoteExcelImportResult(2,null,List.of("bad row")))); verifyNoInteractions(repository); }
    // Skips a result without either a note or validation errors.
    @Test void skipsEmptyResult() { writer.write(Chunk.of(new NoteExcelImportResult(3,null,List.of()))); verifyNoInteractions(repository); }
    // Saves valid results while skipping invalid results in the same chunk.
    @Test void handlesMixedRows() { Note good=new Note(); writer.write(Chunk.of(new NoteExcelImportResult(1,good,List.of()),new NoteExcelImportResult(2,null,List.of("bad")))); verify(repository).save(good); verifyNoMoreInteractions(repository); }
    // Persists every valid note in a chunk.
    @Test void savesMultipleValidNotes() { Note first=new Note(), second=new Note(); writer.write(Chunk.of(new NoteExcelImportResult(1,first,List.of()),new NoteExcelImportResult(2,second,List.of()))); verify(repository).save(first); verify(repository).save(second); }
}
