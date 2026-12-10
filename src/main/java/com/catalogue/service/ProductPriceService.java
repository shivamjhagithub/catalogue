package com.catalogue.service;

import com.catalogue.dto.ProductPriceDto;
import com.catalogue.entity.Product;
import com.catalogue.entity.ProductPrice;
import com.catalogue.repository.ProductPriceRepository;
import com.catalogue.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductPriceService {

    private final ProductPriceRepository productPriceRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public List<ProductPriceDto> getProductPrices(Long productId) {
        return productPriceRepository.findByProductId(productId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductPriceDto createPrice(ProductPriceDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + dto.getProductId()));

        ProductPrice price = ProductPrice.builder()
                .product(product)
                .amount(dto.getAmount())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "INR")
                .build();

        price = productPriceRepository.save(price);
        productService.indexProduct(product);
        return toDto(price);
    }

    @Transactional
    public ProductPriceDto updatePrice(Long id, ProductPriceDto dto) {
        ProductPrice price = productPriceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Price not found: " + id));

        if (dto.getAmount() != null) price.setAmount(dto.getAmount());
        if (dto.getCurrency() != null) price.setCurrency(dto.getCurrency());

        price = productPriceRepository.save(price);
        productService.indexProduct(price.getProduct());
        return toDto(price);
    }

    @Transactional
    public void deletePrice(Long id) {
        ProductPrice price = productPriceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Price not found: " + id));
        Product product = price.getProduct();
        productPriceRepository.deleteById(id);
        productService.indexProduct(product);
    }

    private ProductPriceDto toDto(ProductPrice price) {
        return ProductPriceDto.builder()
                .id(price.getId())
                .productId(price.getProduct().getId())
                .amount(price.getAmount())
                .currency(price.getCurrency())
                .build();
    }
}
