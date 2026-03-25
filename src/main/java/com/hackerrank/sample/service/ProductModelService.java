package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ModelDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductModelService {
    // WRITE
    void deleteModelById(Long id);

    Long createModel(ModelDto modelDto);

    void updateModel(ModelDto modelDto);

    // READ
    ModelDto getModelById(Long id);

    Page<ModelDto> getAllModels(Pageable pageable);
}
