package com.notesapi.notesapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Type-safe configuration properties for Notes API.
 * Maps properties starting with 'app.notes' from application.properties.
 */
@Configuration
@ConfigurationProperties(prefix = "app.notes")
public class NoteAppProperties {

    private int defaultPageSize = 10;
    private int maxPageSize = 50;

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(int maxPageSize) {
        this.maxPageSize = maxPageSize;
    }
}
