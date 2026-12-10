package com.catalogue.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "attribute_definition")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "data_type", nullable = false)
    private String dataType;

    private String unit;

    @Column(nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
}
