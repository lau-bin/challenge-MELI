package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.service.ProductModelService;

import java.net.URI;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = Constants.BASE_PATH + "model")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Model", description = "Admin operations for managing product models")
public class ModelController {

    private final ProductModelService modelService;


    @Operation(
            summary = "Create a new model",
            description = "Creates a new product model and returns the location of the created resource"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Model created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required"),
            @ApiResponse(responseCode = "422", description = "Invalid reference"),
            @ApiResponse(responseCode = "409", description = "Business exception")
    })
    @PostMapping
    public ResponseEntity<Void> createNewModel(
            @Parameter(description = "Model data to create", required = true)
            @Valid @NotNull @RequestBody ModelDto model
    ) {
       return ResponseEntity.created(URI.create(modelService.createModel(model).toString())).build();
    }

    @Operation(
            summary = "Idempotent delete model by ID",
            description = "Deletes an existing model by its ID, returns 200 even if the resource does not exist"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Model deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Model not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteModelById(
            @Parameter(description = "ID of the model to delete", example = "1", required = true)
            @PathVariable Long id
    ) {
        modelService.deleteModelById(id);
    }
}
