package com.catalogue.repository;

import com.catalogue.entity.AttributeOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttributeOptionRepository extends JpaRepository<AttributeOption, Long> {
    List<AttributeOption> findByAttributeId(Long attributeId);
    List<AttributeOption> findByAttributeIdAndStatus(Long attributeId, String status);
}
