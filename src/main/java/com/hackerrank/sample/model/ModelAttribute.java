package com.hackerrank.sample.model;

import com.hackerrank.sample.repository.Audit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Columns;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "model_attribute")
public class ModelAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @NonNull
    @JoinColumn(name = "definition_id", nullable = false)
    private AttributeDefinition attributeDefinition;

    @Column(name = "attribute_value")
    @Nullable
    private String value;

    @ManyToOne
    @JoinColumn(name = "product_model_id")
    private ProductModel productModel;

    @Embedded @NonNull
    private Audit audit;
}
