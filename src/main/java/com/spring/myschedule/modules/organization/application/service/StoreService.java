package com.spring.myschedule.modules.organization.application.service;

import com.spring.myschedule.modules.organization.application.dto.StoreRequest;
import com.spring.myschedule.modules.organization.application.dto.StoreResponse;
import com.spring.myschedule.modules.organization.application.mapper.StoreMapper;
import com.spring.myschedule.modules.organization.domain.Store;
import com.spring.myschedule.modules.organization.infrastructure.persistence.StoreRepository;
import com.spring.myschedule.shared.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final StoreMapper mapper;

    @Transactional
    @CacheEvict(value = "stores", allEntries = true)
    public Result<StoreResponse> createStore(StoreRequest request) {
        if (storeRepository.existsByCodeAndIsDeletedFalse(request.code())) {
            return Result.failure(Result.Error.of("STORE_CODE_DUPLICATE", "The provided store code is already in use."));
        }

        Store store = mapper.toEntity(request);

        try {
            store.updateTimezone(request.timezone());
        } catch (IllegalArgumentException e) {
            return Result.failure(Result.Error.of("INVALID_TIMEZONE", e.getMessage()));
        }

        Store savedStore = storeRepository.save(store);
        return Result.success(mapper.toResponse(savedStore));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "stores", key = "#id")
    public Result<StoreResponse> getStore(UUID id) {
        return storeRepository.findByIdAndIsDeletedFalse(id)
                .map(store -> Result.success(mapper.toResponse(store)))
                .orElseGet(() -> Result.failure(Result.Error.of("STORE_NOT_FOUND", "Store could not be located.")));
    }
}