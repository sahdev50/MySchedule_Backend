package com.spring.myschedule.modules.organization.infrastructure.web;

import com.spring.myschedule.modules.organization.application.dto.DepartmentRequest;
import com.spring.myschedule.modules.organization.application.dto.DepartmentResponse;
import com.spring.myschedule.modules.organization.application.service.DepartmentService;
import com.spring.myschedule.shared.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping("/departments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OWNER', 'REGIONAL_MANAGER', 'STORE_MANAGER')")
    public ResponseEntity<?> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        Result<DepartmentResponse> result = departmentService.createDepartment(request);
        if (result.isFailure()) {
            if (result.getError().code().equals("STORE_NOT_FOUND")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result.getError());
            }
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result.getError());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(result.getValue());
    }

    @GetMapping("/stores/{storeId}/departments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'OWNER', 'REGIONAL_MANAGER', 'STORE_MANAGER', 'SHIFT_MANAGER', 'SUPERVISOR')")
    public ResponseEntity<?> getDepartmentsByStore(@PathVariable UUID storeId) {
        Result<List<DepartmentResponse>> result = departmentService.getDepartmentsByStore(storeId);
        if (result.isFailure()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result.getError());
        }
        return ResponseEntity.ok(result.getValue());
    }
}