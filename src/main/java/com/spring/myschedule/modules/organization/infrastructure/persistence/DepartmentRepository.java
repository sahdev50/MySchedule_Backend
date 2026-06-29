package com.spring.myschedule.modules.organization.infrastructure.persistence;

import com.spring.myschedule.modules.organization.domain.Department;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    @EntityGraph(attributePaths = {"store"})
    List<Department> findByStoreIdAndIsDeletedFalse(UUID storeId);

    boolean existsByStoreIdAndNameAndIsDeletedFalse(UUID storeId, String name);
}