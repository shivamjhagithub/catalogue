package com.catalogue.controller;

import com.catalogue.dto.SearchRequest;
import com.catalogue.search.ProductDocument;
import com.catalogue.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<List<ProductDocument>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "ACTIVE") String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size) {

        SearchRequest request = SearchRequest.builder()
                .query(q)
                .category(category)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .status(status)
                .page(page)
                .size(size)
                .build();

        return ResponseEntity.ok(searchService.search(request));
    }

    @GetMapping("/suggest")
    public ResponseEntity<List<ProductDocument>> suggest(@RequestParam String q) {
        return ResponseEntity.ok(searchService.suggest(q));
    }
}
