package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.ProductModel;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModelRepository extends JpaRepository<ProductModel, Long> {
    @Transactional
    void deleteById(Long id);
}
