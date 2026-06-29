package com.spring.myschedule.modules.organization.application.mapper;

import com.spring.myschedule.modules.organization.application.dto.DepartmentRequest;
import com.spring.myschedule.modules.organization.application.dto.DepartmentResponse;
import com.spring.myschedule.modules.organization.domain.Department;
import com.spring.myschedule.modules.organization.domain.Store;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DepartmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "store", source = "store")
    @Mapping(target = "name", source = "request.name")
    Department toEntity(DepartmentRequest request, Store store);

    @Mapping(target = "storeId", source = "department.store.id")
    DepartmentResponse toResponse(Department department);
}
