package com.demoapps.ecommerce.controller;

import com.appstrange.demoapp.common.model.OnCreate;
import com.appstrange.demoapp.common.response.RestData;
import com.appstrange.demoapp.common.response.RestResponse;
import com.demoapps.ecommerce.model.CategoryViewDTO;
import com.demoapps.ecommerce.model.CategoryWriteDTO;
import com.demoapps.ecommerce.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/ecommerce/product/category")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @PostMapping("/create")
    public ResponseEntity<RestData> createCategory(
            @RequestBody @Validated(OnCreate.class) CategoryWriteDTO categoryWriteDTO
            ) {
        CategoryViewDTO createdCategory = categoryService.createCategory(categoryWriteDTO);
        RestData data = RestResponse.success(createdCategory, "Category successfully created");
        return new ResponseEntity<>(data, HttpStatus.CREATED);
    }
}
