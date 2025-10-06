package org.example.events_backend.repositories;

import org.example.events_backend.entities.Category;

import java.util.List;

public interface CategoryRepository {
    public int countCategory();
    public List<Category> getAllCategoriesPaged(int page, int size);
    public List<Category> getAll();
    public Category getByCategoryName(String categoryName);
    public Category add(Category category);
    public void update(Category category);
    public boolean delete(String categoryName);
}
