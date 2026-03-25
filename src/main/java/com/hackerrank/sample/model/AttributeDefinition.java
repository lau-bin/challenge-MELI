package com.hackerrank.sample.model;

import com.hackerrank.sample.repository.Audit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * @implSpec Model attribute definition, before a model can have an attribute, this record must be created with the same code
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "attribute_definition")
public class AttributeDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private String code;

    @NonNull
    private String name;

    @Nullable
    private String unit;

    private boolean comparable;

    @Embedded @NonNull
    private Audit audit;
}
