package com.catalogue.controller;

import com.catalogue.dto.CatalogImportRequest;
import com.catalogue.service.CatalogImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CatalogImportController {

    private final CatalogImportService importService;

    /** Create categories, attributes, mappings and products from a single JSON body. */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importCatalog(@RequestBody CatalogImportRequest request) {
        return ResponseEntity.ok(importService.importCatalog(request));
    }
}
