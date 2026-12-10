package com.catalogue.repository;

import com.catalogue.entity.CategoryAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttribute, Long> {
    List<CategoryAttribute> findByCategoryId(Long categoryId);
    List<CategoryAttribute> findByAttributeId(Long attributeId);
    java.util.Optional<CategoryAttribute> findByCategoryIdAndAttributeId(Long categoryId, Long attributeId);
}
