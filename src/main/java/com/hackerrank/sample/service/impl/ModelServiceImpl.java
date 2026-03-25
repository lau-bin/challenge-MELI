package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.exception.BadRequestException;
import com.hackerrank.sample.exception.ResourceNotFoundException;
import com.hackerrank.sample.exception.UnprocessableEntityException;
import com.hackerrank.sample.mapper.ProductModelMapper;
import com.hackerrank.sample.repository.ProductModelRepository;

import com.hackerrank.sample.service.ProductModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ProductModelService {

    private final ProductModelRepository modelRepository;
    private final ProductModelMapper productModelMapper;

    @Override
    @Transactional
    public void deleteModelById(Long id) {
        modelRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Long createModel(ModelDto modelDto) {
        var model = productModelMapper.fromDto(modelDto);
        model.getImages().forEach(img->img.setProductModel(model));
        model.getCustomAttributes().forEach(attr->attr.setProductModel(model));
        try {
            return modelRepository.save(model).getId();
        } catch (DataIntegrityViolationException e){
            throw new UnprocessableEntityException();
        }
    }

    @Override
    @Transactional
    public void updateModel(ModelDto modelDto) {
        if (modelDto.id() == null) {
            throw new BadRequestException("Missing model id");
        }
        var model = productModelMapper.fromDto(modelDto);
        model.getImages().forEach(img->img.setProductModel(model));
        model.getCustomAttributes().forEach(attr->attr.setProductModel(model));
        modelRepository.save(model);
    }

    @Override
    @Transactional(readOnly = true)
    public ModelDto getModelById(Long id) {
        return modelRepository.findById(id).map(productModelMapper::toDto).orElseThrow(ResourceNotFoundException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ModelDto> getAllModels(Pageable pageable) {
        return modelRepository.findAll(pageable).map(productModelMapper::toDto);
    }
}
