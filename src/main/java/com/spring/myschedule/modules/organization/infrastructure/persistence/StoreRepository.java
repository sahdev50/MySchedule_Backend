package com.spring.myschedule.modules.organization.infrastructure.persistence;

import com.spring.myschedule.modules.organization.domain.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StoreRepository extends JpaRepository<Store, UUID> {
    boolean existsByCodeAndIsDeletedFalse(String code);
    Optional<Store> findByIdAndIsDeletedFalse(UUID id);
}