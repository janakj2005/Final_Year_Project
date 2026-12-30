package com.healthcare.healthcare_system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.healthcare.healthcare_system.dto.ml.MlPredictionRequest;
import com.healthcare.healthcare_system.dto.ml.MlPredictionResponse;

@Service
public class MlPredictionService {

    private final RestClient restClient;


    public MlPredictionService(
            @Value("${ml.service.url}") String mlServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(mlServiceUrl)
                .build();
    }


    public MlPredictionResponse predict(
            MlPredictionRequest request) {

        return restClient
                .post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(MlPredictionResponse.class);
    }
}