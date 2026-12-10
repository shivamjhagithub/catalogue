package com.catalogue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductAttributeDto {
    private Long id;

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Attribute ID is required")
    private Long attributeId;

    private String attributeName;
    private String attributeCode;
    private String dataType;
    private String unit;
    private String stringValue;
    private Double numberValue;
    private Boolean booleanValue;
}
