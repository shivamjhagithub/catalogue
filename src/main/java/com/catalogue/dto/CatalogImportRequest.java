package com.catalogue.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * One JSON document that can create categories, attributes, category-attribute mappings
 * and products (with prices and attribute values). Everything is referenced by CODE / SKU
 * (not numeric ids) and existing records are reused, so the call is safe to repeat.
 */
@Getter
@Setter
public class CatalogImportRequest {
    private List<CategoryItem> categories = new ArrayList<>();
    private List<AttributeItem> attributes = new ArrayList<>();
    private List<CategoryAttributeItem> categoryAttributes = new ArrayList<>();
    private List<ProductItem> products = new ArrayList<>();

    @Getter @Setter
    public static class CategoryItem {
        private String code;
        private String name;
        private String description;
        private String parentCode;   // must already exist or appear earlier in the list
        private String status;
    }

    @Getter @Setter
    public static class AttributeItem {
        private String code;
        private String name;
        private String dataType;     // STRING | NUMBER | BOOLEAN
        private String unit;
        private List<OptionItem> options = new ArrayList<>();
    }

    @Getter @Setter
    public static class OptionItem {
        private String value;
        private String label;
    }

    @Getter @Setter
    public static class CategoryAttributeItem {
        private String categoryCode;
        private String attributeCode;
        private Boolean isRequired;
    }

    @Getter @Setter
    public static class ProductItem {
        private String sku;
        private String name;
        private String description;
        private String categoryCode;
        private String status;
        private BigDecimal price;
        private String currency;
        /** attribute code -> value (string, number or boolean) */
        private java.util.Map<String, Object> attributes = new java.util.LinkedHashMap<>();
    }
}
