package com.spring.myschedule.modules.organization.infrastructure.web;

import com.spring.myschedule.modules.organization.application.dto.StoreRequest;
import com.spring.myschedule.modules.organization.application.dto.StoreResponse;
import com.spring.myschedule.modules.organization.application.service.StoreService;
import com.spring.myschedule.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OWNER')")
    public ResponseEntity<?> createStore(@Valid @RequestBody StoreRequest request) {
        Result<StoreResponse> result = storeService.createStore(request);
        if (result.isFailure()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result.getError());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(result.getValue());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OWNER', 'REGIONAL_MANAGER', 'STORE_MANAGER')")
    public ResponseEntity<?> getStore(@PathVariable UUID id) {
        Result<StoreResponse> result = storeService.getStore(id);
        if (result.isFailure()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result.getError());
        }
        return ResponseEntity.ok(result.getValue());
    }
}