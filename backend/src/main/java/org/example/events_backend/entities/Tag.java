package org.example.events_backend.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Tag {
    @JsonProperty("tag_name")
    private String tagName;

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
}
