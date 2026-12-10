package com.catalogue.controller;

import com.catalogue.dto.ProductPriceDto;
import com.catalogue.service.ProductPriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prices")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductPriceController {

    private final ProductPriceService productPriceService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductPriceDto>> getProductPrices(@PathVariable Long productId) {
        return ResponseEntity.ok(productPriceService.getProductPrices(productId));
    }

    @PostMapping
    public ResponseEntity<ProductPriceDto> createPrice(@Valid @RequestBody ProductPriceDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productPriceService.createPrice(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductPriceDto> updatePrice(@PathVariable Long id, @RequestBody ProductPriceDto dto) {
        return ResponseEntity.ok(productPriceService.updatePrice(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrice(@PathVariable Long id) {
        productPriceService.deletePrice(id);
        return ResponseEntity.noContent().build();
    }
}
