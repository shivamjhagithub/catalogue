package com.catalogue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeOptionDto {
    private Long id;

    @NotNull(message = "Attribute ID is required")
    private Long attributeId;

    @NotBlank(message = "Value is required")
    private String value;

    @NotBlank(message = "Label is required")
    private String label;

    private String status;
}
