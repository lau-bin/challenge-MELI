package com.hackerrank.sample.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductModel implements Serializable {
    @Id
    private Long id;

    private String name;

    private String brand;

    private BigDecimal price;

    private String currencyCode;

    private String imageUrlPath;

    private String description;

    private String shortDescription;

    private Integer rating;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, String> customSpecifications;

}
