package com.hackerrank.sample.controller.public_access;

import com.hackerrank.sample.controller.Constants;
import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.dto.list.ListItemDto;
import com.hackerrank.sample.dto.list.ModelListComparisonDto;
import com.hackerrank.sample.dto.matrix.ModelMatrixComparisonDto;
import com.hackerrank.sample.dto.query.ModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelComparisonSearchQuery;
import com.hackerrank.sample.service.ModelComparisonService;
import com.hackerrank.sample.service.ModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = Constants.BASE_PUBLIC_PATH + "model")
@RequiredArgsConstructor
public class PublicModelController {

    private final ModelService modelService;
    private final ModelComparisonService modelComparisonService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ModelDto> getAllModels() {
        return modelService.getAllModels();
    }

    @GetMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ListItemDto getModelById(@PathVariable Long id) {
        return modelService.getModelById(id);
    }

    @PostMapping(value = "/compare-matrix")
    @ResponseStatus(HttpStatus.OK)
    public ModelMatrixComparisonDto compareModels(ModelComparisonMatrixQuery request) {
        return modelComparisonService.getComparisonMatrix(request);
    }

    @PostMapping(value = "/compare-list")
    @ResponseStatus(HttpStatus.OK)
    public ModelListComparisonDto compareModels(ModelComparisonSearchQuery request) {
        return modelComparisonService.getComparisonList(request);
    }
}
