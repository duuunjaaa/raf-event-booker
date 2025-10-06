package org.example.events_backend.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

public class Category {
    @NotNull(message = "Category name field is required")
    @NotEmpty(message = "Category name field cannot be empty")
    @JsonProperty("category_name")
    private String categoryName;

    @NotNull(message = "Category description field is required")
    @NotEmpty(message = "Category description field cannot be empty")
    private String description;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
