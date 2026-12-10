package com.catalogue.controller;

import com.catalogue.dto.ProductAttributeDto;
import com.catalogue.service.ProductAttributeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-attributes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductAttributeController {

    private final ProductAttributeService productAttributeService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductAttributeDto>> getProductAttributes(@PathVariable Long productId) {
        return ResponseEntity.ok(productAttributeService.getProductAttributes(productId));
    }

    @PostMapping
    public ResponseEntity<ProductAttributeDto> setProductAttribute(@Valid @RequestBody ProductAttributeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productAttributeService.setProductAttribute(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductAttribute(@PathVariable Long id) {
        productAttributeService.deleteProductAttribute(id);
        return ResponseEntity.noContent().build();
    }
}
