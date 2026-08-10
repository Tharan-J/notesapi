package com.notesapi.notesapi.dto;

/**
 * Data Transfer Object representing a note creation/update request.
 * Contains only the fields clients are allowed to send.
 */
public class NoteRequest {
    private String title;
    private String content;
    private Boolean favorite;

    public NoteRequest() {
    }

    public NoteRequest(String title, String content, Boolean favorite) {
        this.title = title;
        this.content = content;
        this.favorite = favorite;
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
}
