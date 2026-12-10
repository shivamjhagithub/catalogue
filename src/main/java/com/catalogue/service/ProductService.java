package com.catalogue.service;

import com.catalogue.dto.ProductAttributeDto;
import com.catalogue.dto.ProductDto;
import com.catalogue.entity.*;
import com.catalogue.repository.*;
import com.catalogue.search.ProductDocument;
import com.catalogue.search.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductAttributeRepository productAttributeRepository;
    private final ProductPriceRepository productPriceRepository;
    private final ProductSearchRepository productSearchRepository;

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
        return toDto(product);
    }

    public List<ProductDto> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto createProduct(ProductDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));

        Product product = Product.builder()
                .category(category)
                .sku(dto.getSku())
                .name(dto.getName())
                .description(dto.getDescription())
                .status(dto.getStatus() != null ? dto.getStatus() : "ACTIVE")
                .build();

        product = productRepository.save(product);
        indexProduct(product);
        return toDto(product);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        if (dto.getName() != null) product.setName(dto.getName());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getStatus() != null) product.setStatus(dto.getStatus());

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));
            product.setCategory(category);
        }

        product = productRepository.save(product);
        indexProduct(product);
        return toDto(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        productSearchRepository.deleteById(String.valueOf(id));
    }

    public void indexProduct(Product detached) {
        try {
            // reload with category/attributes fetched so this works outside a session (e.g. the CDC thread)
            Product product = productRepository.findByIdWithCategory(detached.getId())
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + detached.getId()));
            List<ProductAttribute> attrs = productAttributeRepository.findByProductIdWithAttribute(product.getId());
            List<ProductPrice> prices = productPriceRepository.findByProductId(product.getId());

            ProductDocument doc = ProductDocument.builder()
                    .id(String.valueOf(product.getId()))
                    .name(product.getName())
                    .description(product.getDescription())
                    .sku(product.getSku())
                    .status(product.getStatus())
                    .categoryCode(product.getCategory().getCode())
                    .categoryName(product.getCategory().getName())
                    .build();

            if (!prices.isEmpty()) {
                doc.setPrice(prices.get(0).getAmount());
                doc.setCurrency(prices.get(0).getCurrency());
            }

            List<ProductDocument.AttributeValue> attrValues = new ArrayList<>();
            for (ProductAttribute attr : attrs) {
                String value = "";
                if (attr.getStringValue() != null) value = attr.getStringValue();
                else if (attr.getNumberValue() != null) value = String.valueOf(attr.getNumberValue());
                else if (attr.getBooleanValue() != null) value = String.valueOf(attr.getBooleanValue());

                attrValues.add(ProductDocument.AttributeValue.builder()
                        .code(attr.getAttribute().getCode())
                        .name(attr.getAttribute().getName())
                        .value(value)
                        .unit(attr.getAttribute().getUnit())
                        .build());
            }
            doc.setAttributes(attrValues);

            productSearchRepository.save(doc);
            log.info("Indexed product {} in Elasticsearch", product.getId());
        } catch (Exception e) {
            log.error("Failed to index product {} in Elasticsearch: {}", detached.getId(), e.getMessage());
        }
    }

    public void reindexAllProducts() {
        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            indexProduct(product);
        }
        log.info("Re-indexed {} products", products.size());
    }

    private ProductDto toDto(Product product) {
        List<ProductAttribute> attrs = productAttributeRepository.findByProductId(product.getId());
        List<ProductPrice> prices = productPriceRepository.findByProductId(product.getId());

        ProductDto dto = ProductDto.builder()
                .id(product.getId())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .status(product.getStatus())
                .build();

        if (!prices.isEmpty()) {
            dto.setPrice(prices.get(0).getAmount());
            dto.setCurrency(prices.get(0).getCurrency());
        }

        dto.setAttributes(attrs.stream().map(attr -> ProductAttributeDto.builder()
                .id(attr.getId())
                .productId(product.getId())
                .attributeId(attr.getAttribute().getId())
                .attributeName(attr.getAttribute().getName())
                .attributeCode(attr.getAttribute().getCode())
                .dataType(attr.getAttribute().getDataType())
                .unit(attr.getAttribute().getUnit())
                .stringValue(attr.getStringValue())
                .numberValue(attr.getNumberValue())
                .booleanValue(attr.getBooleanValue())
                .build()).collect(Collectors.toList()));

        return dto;
    }
}
