package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.list.ListItemDto;
import com.hackerrank.sample.service.ModelService;

import java.net.URI;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = Constants.BASE_PATH + "model")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;


    @PostMapping
    public ResponseEntity<Void> createNewModel(@RequestBody @Valid ListItemDto model) {
       return ResponseEntity.created(URI.create(modelService.createModel(model).toString())).build();
    }

    @PostMapping(value = "/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllModels() {
        modelService.deleteAllModels();
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteModelById(@PathVariable Long id) {
        modelService.deleteModelById(id);
    }
}
