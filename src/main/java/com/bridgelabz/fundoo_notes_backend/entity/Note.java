package com.bridgelabz.fundoo_notes_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a note stored in the Fundoo Notes database.
 * Maps each note to its owning User and tracks note state flags.
 */

// UC8: Create Note Entity and NoteRepository
@Entity
@Table(name = "notes")
@Getter
@Setter
@NoArgsConstructor
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private boolean pinned;

    private boolean archived;

    private boolean trashed;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
