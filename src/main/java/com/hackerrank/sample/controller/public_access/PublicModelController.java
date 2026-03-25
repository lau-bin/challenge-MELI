package com.hackerrank.sample.controller.public_access;

import com.hackerrank.sample.controller.Constants;
import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.dto.list.ModelListComparisonDto;
import com.hackerrank.sample.dto.matrix.ModelMatrixComparisonDto;
import com.hackerrank.sample.dto.query.ModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelComparisonSearchQuery;
import com.hackerrank.sample.service.GetComparisonListQueryHandler;
import com.hackerrank.sample.service.GetComparisonMatrixQueryHandler;
import com.hackerrank.sample.service.ProductModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = Constants.BASE_PUBLIC_PATH + "model")
@RequiredArgsConstructor
@Tag(name = "Public Models", description = "Public endpoints for browsing and comparing product models")
public class PublicModelController {

    private final ProductModelService modelService;
    private final GetComparisonMatrixQueryHandler comparisonMatrixQueryHandler;
    private final GetComparisonListQueryHandler comparisonListQueryHandler;


    @Operation(
            summary = "Get all models (paginated)",
            description = "Returns a paginated list of product models with optional sorting and paging"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Models retrieved successfully")
    })
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<ModelDto> getAllModels(@ParameterObject Pageable pageable) {
        return modelService.getAllModels(pageable);
    }

    @Operation(
            summary = "Get model by ID",
            description = "Returns detailed information about a specific model"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Model found"),
            @ApiResponse(responseCode = "404", description = "Model not found")
    })
    @GetMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ModelDto getModelById(
            @Parameter(description = "ID of the model", example = "1", required = true)
            @PathVariable Long id
    ) {
        return modelService.getModelById(id);
    }

    @Operation(
            summary = "Compare models (matrix view)",
            description = "Returns a comparison matrix for a given set of models and ranking criteria"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comparison matrix generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping(value = "/comparison-matrix")
    @ResponseStatus(HttpStatus.OK)
    public ModelMatrixComparisonDto compareModels(
            @Parameter(description = "Comparison matrix query", required = true)
            @Valid @NotNull @RequestBody ModelComparisonMatrixQuery request
    ) {
        return comparisonMatrixQueryHandler.getComparisonMatrix(request);
    }

    @Operation(
            summary = "Compare models (list view)",
            description = "Returns a ranked list of models based on filters and ranking criteria"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comparison list generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping(value = "/comparison-list")
    @ResponseStatus(HttpStatus.OK)
    public ModelListComparisonDto compareModels(
            @Parameter(description = "Comparison search query", required = true)
            @Valid @NotNull @RequestBody ModelComparisonSearchQuery request
    ) {
        return comparisonListQueryHandler.getComparisonList(request);
    }
}
