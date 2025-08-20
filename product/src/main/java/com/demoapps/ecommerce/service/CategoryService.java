package com.demoapps.ecommerce.service;

import com.demoapps.ecommerce.database.entity.Category;
import com.demoapps.ecommerce.database.repository.CategoryRepository;
import com.demoapps.ecommerce.model.CategoryViewDTO;
import com.demoapps.ecommerce.model.CategoryWriteDTO;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(
            CategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryViewDTO createCategory(@Valid CategoryWriteDTO categoryWriteDTO) {
        return mapCategoryToDTO(
                categoryRepository.save(
                        mapCategory(
                                categoryWriteDTO
                        )
                )
        );
    }

    public Category mapCategory(CategoryWriteDTO categoryWriteDTO) {
        return Category.builder()
                .name(categoryWriteDTO.getName())
                .description(
                        Optional.ofNullable(
                                categoryWriteDTO.getDescription()
                        ).orElse("")
                ).build();
    }

    public CategoryViewDTO mapCategoryToDTO(Category category) {
        return CategoryViewDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
