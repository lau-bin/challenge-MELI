package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.dto.list.ListItemDto;
import com.hackerrank.sample.repository.ModelRepository;

import java.util.List;

import com.hackerrank.sample.service.ModelService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;

    @Override
    @Transactional
    public void deleteAllModels() {
        modelRepository.deleteAllInBatch();
    }

    @Override
    @Transactional
    public void deleteModelById(Long id) {
        modelRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Long createModel(ListItemDto model) {
        return null;
    }

    @Override
    @Transactional
    public ListItemDto getModelById(Long id) {
        return null;
    }

    @Override
    @Transactional
    public List<ModelDto> getAllModels() {
        return null;
    }
}
