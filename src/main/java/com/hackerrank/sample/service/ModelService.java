package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.list.ListItemDto;

import java.util.List;

public interface ModelService {
    void deleteModelById(Long id);

    Long createModel(ListItemDto model);

    ListItemDto getModelById(Long id);

    List<ListItemDto> getAllModels();
}
