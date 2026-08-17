package com.transithub.operator.controller;

import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/operators")
@Tag(name = "Operator API", description = "Endpoints for transport operators (FUTA, Thành Bưởi, Hoàng Long...)")
public class OperatorController {

    private final TransportOperatorRepository transportOperatorRepository;

    public OperatorController(TransportOperatorRepository transportOperatorRepository) {
        this.transportOperatorRepository = transportOperatorRepository;
    }

    @GetMapping
    @Operation(summary = "Get all transport operators", description = "Retrieve list of registered bus/train operators in Vietnam")
    public ResponseEntity<List<TransportOperator>> getAllOperators() {
        return ResponseEntity.ok(transportOperatorRepository.findAll());
    }
}
