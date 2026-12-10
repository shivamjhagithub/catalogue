package com.catalogue.service;

import com.catalogue.dto.ProductAttributeDto;
import com.catalogue.entity.AttributeDefinition;
import com.catalogue.entity.Product;
import com.catalogue.entity.ProductAttribute;
import com.catalogue.repository.AttributeDefinitionRepository;
import com.catalogue.repository.ProductAttributeRepository;
import com.catalogue.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductAttributeService {

    private final ProductAttributeRepository productAttributeRepository;
    private final ProductRepository productRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final ProductService productService;

    public List<ProductAttributeDto> getProductAttributes(Long productId) {
        return productAttributeRepository.findByProductId(productId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductAttributeDto setProductAttribute(ProductAttributeDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + dto.getProductId()));
        AttributeDefinition attr = attributeDefinitionRepository.findById(dto.getAttributeId())
                .orElseThrow(() -> new RuntimeException("Attribute not found: " + dto.getAttributeId()));

        ProductAttribute pa = productAttributeRepository
                .findByProductIdAndAttributeId(dto.getProductId(), dto.getAttributeId())
                .orElse(ProductAttribute.builder()
                        .product(product)
                        .attribute(attr)
                        .build());

        switch (attr.getDataType().toUpperCase()) {
            case "STRING" -> pa.setStringValue(dto.getStringValue());
            case "NUMBER" -> pa.setNumberValue(dto.getNumberValue());
            case "BOOLEAN" -> pa.setBooleanValue(dto.getBooleanValue());
        }

        pa = productAttributeRepository.save(pa);
        productService.indexProduct(product);
        return toDto(pa);
    }

    @Transactional
    public void deleteProductAttribute(Long id) {
        ProductAttribute pa = productAttributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product attribute not found: " + id));
        Product product = pa.getProduct();
        productAttributeRepository.deleteById(id);
        productService.indexProduct(product);
    }

    private ProductAttributeDto toDto(ProductAttribute pa) {
        return ProductAttributeDto.builder()
                .id(pa.getId())
                .productId(pa.getProduct().getId())
                .attributeId(pa.getAttribute().getId())
                .attributeName(pa.getAttribute().getName())
                .attributeCode(pa.getAttribute().getCode())
                .dataType(pa.getAttribute().getDataType())
                .unit(pa.getAttribute().getUnit())
                .stringValue(pa.getStringValue())
                .numberValue(pa.getNumberValue())
                .booleanValue(pa.getBooleanValue())
                .build();
    }
}
