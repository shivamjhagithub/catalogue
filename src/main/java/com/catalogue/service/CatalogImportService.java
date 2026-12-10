package com.catalogue.service;

import com.catalogue.dto.*;
import com.catalogue.dto.CatalogImportRequest.*;
import com.catalogue.entity.AttributeDefinition;
import com.catalogue.entity.Category;
import com.catalogue.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogImportService {

    private final CategoryRepository categoryRepository;
    private final AttributeDefinitionRepository attributeRepository;
    private final ProductRepository productRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final AttributeOptionRepository optionRepository;
    private final CategoryService categoryService;
    private final AttributeService attributeService;
    private final ProductService productService;
    private final ProductAttributeService productAttributeService;
    private final ProductPriceService productPriceService;

    public Map<String, Object> importCatalog(CatalogImportRequest req) {
        List<String> created = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (CategoryItem c : req.getCategories()) {
            try {
                if (categoryRepository.findByCode(c.getCode()).isPresent()) { skipped.add("category:" + c.getCode()); continue; }
                CategoryDto dto = new CategoryDto();
                dto.setCode(c.getCode());
                dto.setName(c.getName());
                dto.setDescription(c.getDescription());
                dto.setStatus(c.getStatus() != null ? c.getStatus() : "ACTIVE");
                if (c.getParentCode() != null) dto.setParentId(categoryId(c.getParentCode()));
                categoryService.createCategory(dto);
                created.add("category:" + c.getCode());
            } catch (Exception e) { errors.add("category:" + c.getCode() + " -> " + e.getMessage()); }
        }

        for (AttributeItem a : req.getAttributes()) {
            try {
                Long attrId;
                Optional<AttributeDefinition> existing = attributeRepository.findByCode(a.getCode());
                if (existing.isPresent()) { attrId = existing.get().getId(); skipped.add("attribute:" + a.getCode()); }
                else {
                    AttributeDefinitionDto dto = new AttributeDefinitionDto();
                    dto.setCode(a.getCode());
                    dto.setName(a.getName());
                    dto.setDataType(a.getDataType() != null ? a.getDataType() : "STRING");
                    dto.setUnit(a.getUnit());
                    dto.setStatus("ACTIVE");
                    attrId = attributeService.createAttribute(dto).getId();
                    created.add("attribute:" + a.getCode());
                }
                for (OptionItem o : a.getOptions()) {
                    boolean exists = attributeService.getOptionsByAttribute(attrId).stream()
                            .anyMatch(x -> Objects.equals(x.getValue(), o.getValue()));
                    if (exists) continue;
                    AttributeOptionDto od = new AttributeOptionDto();
                    od.setAttributeId(attrId);
                    od.setValue(o.getValue());
                    od.setLabel(o.getLabel() != null ? o.getLabel() : o.getValue());
                    od.setStatus("ACTIVE");
                    attributeService.createOption(od);
                    created.add("option:" + a.getCode() + "=" + o.getValue());
                }
            } catch (Exception e) { errors.add("attribute:" + a.getCode() + " -> " + e.getMessage()); }
        }

        for (CategoryAttributeItem ca : req.getCategoryAttributes()) {
            String key = "categoryAttribute:" + ca.getCategoryCode() + "/" + ca.getAttributeCode();
            try {
                Long cid = categoryId(ca.getCategoryCode());
                Long aid = attributeId(ca.getAttributeCode());
                if (categoryAttributeRepository.findByCategoryIdAndAttributeId(cid, aid).isPresent()) { skipped.add(key); continue; }
                CategoryAttributeDto dto = new CategoryAttributeDto();
                dto.setCategoryId(cid);
                dto.setAttributeId(aid);
                dto.setIsRequired(Boolean.TRUE.equals(ca.getIsRequired()));
                dto.setStatus("ACTIVE");
                attributeService.assignAttributeToCategory(dto);
                created.add(key);
            } catch (Exception e) { errors.add(key + " -> " + e.getMessage()); }
        }

        for (ProductItem p : req.getProducts()) {
            String key = "product:" + p.getSku();
            try {
                Long pid;
                var existing = productRepository.findBySku(p.getSku());
                if (existing.isPresent()) { pid = existing.get().getId(); skipped.add(key); }
                else {
                    ProductDto dto = new ProductDto();
                    dto.setSku(p.getSku());
                    dto.setName(p.getName());
                    dto.setDescription(p.getDescription());
                    dto.setCategoryId(categoryId(p.getCategoryCode()));
                    dto.setStatus(p.getStatus() != null ? p.getStatus() : "ACTIVE");
                    pid = productService.createProduct(dto).getId();
                    created.add(key);
                    if (p.getPrice() != null) {
                        ProductPriceDto pr = new ProductPriceDto();
                        pr.setProductId(pid);
                        pr.setAmount(p.getPrice());
                        pr.setCurrency(p.getCurrency() != null ? p.getCurrency() : "INR");
                        productPriceService.createPrice(pr);
                    }
                }
                for (Map.Entry<String, Object> e : p.getAttributes().entrySet()) {
                    ProductAttributeDto pa = new ProductAttributeDto();
                    pa.setProductId(pid);
                    pa.setAttributeId(attributeId(e.getKey()));
                    Object v = e.getValue();
                    if (v instanceof Boolean b) pa.setBooleanValue(b);
                    else if (v instanceof Number n) pa.setNumberValue(n.doubleValue());
                    else if (v != null) pa.setStringValue(v.toString());
                    productAttributeService.setProductAttribute(pa);
                }
            } catch (Exception e) { errors.add(key + " -> " + e.getMessage()); }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("created", created);
        result.put("skippedAlreadyExisting", skipped);
        result.put("errors", errors);
        return result;
    }

    private Long categoryId(String code) {
        return categoryRepository.findByCode(code).map(Category::getId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown category code: " + code));
    }

    private Long attributeId(String code) {
        return attributeRepository.findByCode(code).map(AttributeDefinition::getId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown attribute code: " + code));
    }
}
