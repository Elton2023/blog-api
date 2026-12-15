package com.bloggero.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bloggero.entities.Category;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.CategoryDto;
import com.bloggero.repositories.CategoryRepository;
import com.bloggero.services.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;
	private final ModelMapper modelMapper;

	@Override
	public CategoryDto createCategory(CategoryDto categoryDto) {
		Category category = modelMapper.map(categoryDto, Category.class);
		category.setCategoryId(null);
		return modelMapper.map(categoryRepository.save(category), CategoryDto.class);
	}

	@Override
	public CategoryDto updateCategory(CategoryDto categoryDto, Integer categoryId) {
		Category category = findCategory(categoryId);
		category.setCategoryTitle(categoryDto.getCategoryTitle());
		category.setCategoryDescription(categoryDto.getCategoryDescription());
		return modelMapper.map(categoryRepository.save(category), CategoryDto.class);
	}

	@Override
	public void deleteCategory(Integer categoryId) {
		categoryRepository.delete(findCategory(categoryId));
	}

	@Override
	public CategoryDto getCategory(Integer categoryId) {
		return modelMapper.map(findCategory(categoryId), CategoryDto.class);
	}

	@Override
	public List<CategoryDto> getAllCategories() {
		return categoryRepository.findAll().stream()
				.map(category -> modelMapper.map(category, CategoryDto.class))
				.collect(Collectors.toList());
	}

	private Category findCategory(Integer categoryId) {
		return categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
	}
}
