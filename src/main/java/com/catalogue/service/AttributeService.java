package com.catalogue.service;

import com.catalogue.dto.AttributeDefinitionDto;
import com.catalogue.dto.AttributeOptionDto;
import com.catalogue.dto.CategoryAttributeDto;
import com.catalogue.entity.*;
import com.catalogue.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttributeService {

    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final AttributeOptionRepository attributeOptionRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final CategoryRepository categoryRepository;

    // --- Attribute Definition ---

    public List<AttributeDefinitionDto> getAllAttributes() {
        return attributeDefinitionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public AttributeDefinitionDto getAttributeById(Long id) {
        AttributeDefinition attr = attributeDefinitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute not found: " + id));
        return toDto(attr);
    }

    @Transactional
    public AttributeDefinitionDto createAttribute(AttributeDefinitionDto dto) {
        AttributeDefinition attr = AttributeDefinition.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .dataType(dto.getDataType())
                .unit(dto.getUnit())
                .status(dto.getStatus() != null ? dto.getStatus() : "ACTIVE")
                .build();
        attr = attributeDefinitionRepository.save(attr);
        return toDto(attr);
    }

    @Transactional
    public AttributeDefinitionDto updateAttribute(Long id, AttributeDefinitionDto dto) {
        AttributeDefinition attr = attributeDefinitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attribute not found: " + id));

        if (dto.getName() != null) attr.setName(dto.getName());
        if (dto.getUnit() != null) attr.setUnit(dto.getUnit());
        if (dto.getStatus() != null) attr.setStatus(dto.getStatus());

        attr = attributeDefinitionRepository.save(attr);
        return toDto(attr);
    }

    @Transactional
    public void deleteAttribute(Long id) {
        attributeDefinitionRepository.deleteById(id);
    }

    // --- Attribute Option ---

    public List<AttributeOptionDto> getOptionsByAttribute(Long attributeId) {
        return attributeOptionRepository.findByAttributeId(attributeId).stream()
                .map(this::toOptionDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AttributeOptionDto createOption(AttributeOptionDto dto) {
        AttributeDefinition attr = attributeDefinitionRepository.findById(dto.getAttributeId())
                .orElseThrow(() -> new RuntimeException("Attribute not found: " + dto.getAttributeId()));

        AttributeOption option = AttributeOption.builder()
                .attribute(attr)
                .value(dto.getValue())
                .label(dto.getLabel())
                .status(dto.getStatus() != null ? dto.getStatus() : "ACTIVE")
                .build();
        option = attributeOptionRepository.save(option);
        return toOptionDto(option);
    }

    @Transactional
    public void deleteOption(Long id) {
        attributeOptionRepository.deleteById(id);
    }

    // --- Category Attribute ---

    public List<CategoryAttributeDto> getCategoryAttributes(Long categoryId) {
        return categoryAttributeRepository.findByCategoryId(categoryId).stream()
                .map(this::toCategoryAttributeDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryAttributeDto assignAttributeToCategory(CategoryAttributeDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));
        AttributeDefinition attr = attributeDefinitionRepository.findById(dto.getAttributeId())
                .orElseThrow(() -> new RuntimeException("Attribute not found: " + dto.getAttributeId()));

        CategoryAttribute ca = CategoryAttribute.builder()
                .category(category)
                .attribute(attr)
                .isRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false)
                .status(dto.getStatus() != null ? dto.getStatus() : "ACTIVE")
                .build();
        ca = categoryAttributeRepository.save(ca);
        return toCategoryAttributeDto(ca);
    }

    @Transactional
    public void removeCategoryAttribute(Long id) {
        categoryAttributeRepository.deleteById(id);
    }

    // --- Mappers ---

    private AttributeDefinitionDto toDto(AttributeDefinition attr) {
        List<AttributeOptionDto> options = attributeOptionRepository.findByAttributeId(attr.getId())
                .stream().map(this::toOptionDto).collect(Collectors.toList());

        return AttributeDefinitionDto.builder()
                .id(attr.getId())
                .code(attr.getCode())
                .name(attr.getName())
                .dataType(attr.getDataType())
                .unit(attr.getUnit())
                .status(attr.getStatus())
                .options(options)
                .build();
    }

    private AttributeOptionDto toOptionDto(AttributeOption option) {
        return AttributeOptionDto.builder()
                .id(option.getId())
                .attributeId(option.getAttribute().getId())
                .value(option.getValue())
                .label(option.getLabel())
                .status(option.getStatus())
                .build();
    }

    private CategoryAttributeDto toCategoryAttributeDto(CategoryAttribute ca) {
        return CategoryAttributeDto.builder()
                .id(ca.getId())
                .categoryId(ca.getCategory().getId())
                .attributeId(ca.getAttribute().getId())
                .attributeName(ca.getAttribute().getName())
                .isRequired(ca.getIsRequired())
                .status(ca.getStatus())
                .build();
    }
}
