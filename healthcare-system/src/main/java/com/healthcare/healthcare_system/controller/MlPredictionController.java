package com.healthcare.healthcare_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.healthcare_system.dto.ml.MlPredictionRequest;
import com.healthcare.healthcare_system.dto.ml.MlPredictionResponse;
import com.healthcare.healthcare_system.service.MlPredictionService;

@RestController
@RequestMapping("/api/ml")
public class MlPredictionController {

    private final MlPredictionService mlPredictionService;


    public MlPredictionController(
            MlPredictionService mlPredictionService) {

        this.mlPredictionService =
                mlPredictionService;
    }


    @PostMapping("/predict")
    public ResponseEntity<MlPredictionResponse> predict(
            @RequestBody MlPredictionRequest request) {

        MlPredictionResponse response =
                mlPredictionService.predict(request);

        return ResponseEntity.ok(response);
    }
}