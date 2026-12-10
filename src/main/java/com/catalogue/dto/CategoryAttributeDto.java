package com.catalogue.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryAttributeDto {
    private Long id;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Attribute ID is required")
    private Long attributeId;

    private String attributeName;
    private Boolean isRequired;
    private String status;
}
