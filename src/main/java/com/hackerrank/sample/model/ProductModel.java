package com.hackerrank.sample.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

import com.hackerrank.sample.repository.Audit;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_model")
public class ProductModel implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private String name;

    @ManyToOne @NonNull
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Nullable
    private BigDecimal price;

    @Nullable
    private String currencyCode;

    private String description;

    private String shortDescription;

    @Nullable
    private Integer rating;

    @NonNull
    private OffsetDateTime releaseDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition", nullable = false)
    @NonNull
    private ModelCondition condition;

    @Embedded @NonNull
    private Availability availability;

    @OneToOne(cascade = CascadeType.ALL)
    @Nullable
    private ModelImage primaryImage;

    @OneToOne(cascade = CascadeType.ALL)
    @Nullable
    private ModelImage thumbnail;

    @NonNull
    @OneToMany(mappedBy = "productModel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ModelImage> images;

    @NonNull
    @OneToMany(mappedBy = "productModel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ModelAttribute> customAttributes;

    @Embedded @NonNull
    private Audit audit;
}
