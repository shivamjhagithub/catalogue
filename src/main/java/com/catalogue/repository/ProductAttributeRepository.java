package com.catalogue.repository;

import com.catalogue.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    List<ProductAttribute> findByProductId(Long productId);
    @Query("select pa from ProductAttribute pa join fetch pa.attribute where pa.product.id = :productId")
    List<ProductAttribute> findByProductIdWithAttribute(@Param("productId") Long productId);

    Optional<ProductAttribute> findByProductIdAndAttributeId(Long productId, Long attributeId);
    void deleteByProductId(Long productId);
}
