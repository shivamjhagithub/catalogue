package com.catalogue.controller;

import com.catalogue.dto.AttributeDefinitionDto;
import com.catalogue.dto.AttributeOptionDto;
import com.catalogue.dto.CategoryAttributeDto;
import com.catalogue.service.AttributeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attributes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttributeController {

    private final AttributeService attributeService;

    @GetMapping
    public ResponseEntity<List<AttributeDefinitionDto>> getAllAttributes() {
        return ResponseEntity.ok(attributeService.getAllAttributes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttributeDefinitionDto> getAttributeById(@PathVariable Long id) {
        return ResponseEntity.ok(attributeService.getAttributeById(id));
    }

    @PostMapping
    public ResponseEntity<AttributeDefinitionDto> createAttribute(@Valid @RequestBody AttributeDefinitionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attributeService.createAttribute(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttributeDefinitionDto> updateAttribute(@PathVariable Long id,
                                                                    @RequestBody AttributeDefinitionDto dto) {
        return ResponseEntity.ok(attributeService.updateAttribute(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttribute(@PathVariable Long id) {
        attributeService.deleteAttribute(id);
        return ResponseEntity.noContent().build();
    }

    // --- Options ---

    @GetMapping("/{attributeId}/options")
    public ResponseEntity<List<AttributeOptionDto>> getOptions(@PathVariable Long attributeId) {
        return ResponseEntity.ok(attributeService.getOptionsByAttribute(attributeId));
    }

    @PostMapping("/options")
    public ResponseEntity<AttributeOptionDto> createOption(@Valid @RequestBody AttributeOptionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attributeService.createOption(dto));
    }

    @DeleteMapping("/options/{id}")
    public ResponseEntity<Void> deleteOption(@PathVariable Long id) {
        attributeService.deleteOption(id);
        return ResponseEntity.noContent().build();
    }

    // --- Category Attribute mapping ---

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<CategoryAttributeDto>> getCategoryAttributes(@PathVariable Long categoryId) {
        return ResponseEntity.ok(attributeService.getCategoryAttributes(categoryId));
    }

    @PostMapping("/category")
    public ResponseEntity<CategoryAttributeDto> assignToCategory(@Valid @RequestBody CategoryAttributeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attributeService.assignAttributeToCategory(dto));
    }

    @DeleteMapping("/category/{id}")
    public ResponseEntity<Void> removeCategoryAttribute(@PathVariable Long id) {
        attributeService.removeCategoryAttribute(id);
        return ResponseEntity.noContent().build();
    }
}
