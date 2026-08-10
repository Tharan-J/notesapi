package com.notesapi.notesapi.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a Note.
 * Encapsulates note state and provides type safety.
 */
public class Note {
    private Long id;
    private String title;
    private String content;
    private Boolean favorite;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // No-arg constructor required for deserialization and conventions
    public Note() {
    }

    // All-args constructor for easy instantiation
    public Note(Long id, String title, String content, Boolean favorite, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.favorite = favorite;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
