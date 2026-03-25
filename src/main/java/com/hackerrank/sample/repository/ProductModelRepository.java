package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.ProductModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProductModelRepository extends JpaRepository<ProductModel, Long>, ProductModelScoringRepository {
    @EntityGraph(attributePaths = {
            "primaryImage",
            "thumbnail",
            "brand",
            "customAttributes",
            "customAttributes.attributeDefinition"
    })
    List<ProductModel> findByIdIn(Collection<Long> ids);
}
