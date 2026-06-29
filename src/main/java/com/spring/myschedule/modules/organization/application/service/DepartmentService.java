package com.spring.myschedule.modules.organization.application.service;

import com.spring.myschedule.modules.organization.application.dto.DepartmentRequest;
import com.spring.myschedule.modules.organization.application.dto.DepartmentResponse;
import com.spring.myschedule.modules.organization.application.mapper.DepartmentMapper;
import com.spring.myschedule.modules.organization.domain.Department;
import com.spring.myschedule.modules.organization.domain.Store;
import com.spring.myschedule.modules.organization.infrastructure.persistence.DepartmentRepository;
import com.spring.myschedule.modules.organization.infrastructure.persistence.StoreRepository;
import com.spring.myschedule.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StoreRepository storeRepository;
    private final DepartmentMapper mapper;

    @Transactional
    @CacheEvict(value = "departments", key = "#request.storeId()")
    public Result<DepartmentResponse> createDepartment(DepartmentRequest request) {
        Optional<Store> storeOpt = storeRepository.findByIdAndIsDeletedFalse(request.storeId());
        if (storeOpt.isEmpty()) {
            return Result.failure(Result.Error.of("STORE_NOT_FOUND", "The specified store does not exist."));
        }

        if (departmentRepository.existsByStoreIdAndNameAndIsDeletedFalse(request.storeId(), request.name())) {
            return Result.failure(Result.Error.of("DEPARTMENT_DUPLICATE", "A department with this name already exists in this store."));
        }

        Department department = mapper.toEntity(request, storeOpt.get());
        Department savedDepartment = departmentRepository.save(department);

        return Result.success(mapper.toResponse(savedDepartment));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "departments", key = "#storeId")
    public Result<List<DepartmentResponse>> getDepartmentsByStore(UUID storeId) {
        if (!storeRepository.existsById(storeId)) {
            return Result.failure(Result.Error.of("STORE_NOT_FOUND", "The specified store does not exist."));
        }

        List<DepartmentResponse> departments = departmentRepository.findByStoreIdAndIsDeletedFalse(storeId)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return Result.success(departments);
    }
}