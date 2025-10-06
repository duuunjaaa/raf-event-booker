package org.example.events_backend.services;


import org.example.events_backend.entities.Category;
import org.example.events_backend.repositories.CategoryRepository;

import javax.inject.Inject;
import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    @Inject
    private CategoryRepository categoryRepository;

    public List<Category> getAllCategories() throws SQLException {
        return this.categoryRepository.getAll();
    }

    public int countCategories(){
        return this.categoryRepository.countCategory();
    }
    public List<Category> getCategoriesPaged(int page, int size){
        return this.categoryRepository.getAllCategoriesPaged(page, size);
    }

    public Category addCategory(Category category){
        if (category.getCategoryName() == null || category.getCategoryName().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (category.getDescription() == null || category.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Description of category is required.");
        }
        return this.categoryRepository.add(category);
    }

    public void editCategory(Category category) throws SQLException {
        categoryRepository.update(category);
    }

    public Category getCategoryByCategoryName(String categoryName) throws SQLException {
        return this.categoryRepository.getByCategoryName(categoryName);
    }

    public boolean deleteCategoryByName(String categoryName) {
        return categoryRepository.delete(categoryName);
    }

}
