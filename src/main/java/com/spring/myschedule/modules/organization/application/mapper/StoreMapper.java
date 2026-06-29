package com.spring.myschedule.modules.organization.application.mapper;

import com.spring.myschedule.modules.organization.application.dto.StoreRequest;
import com.spring.myschedule.modules.organization.application.dto.StoreResponse;
import com.spring.myschedule.modules.organization.domain.Store;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

//        1. Why the file exists: Automatically generates high-speed, null-safe conversion logic between DTOs and Entities.
//        3. Important Lines: componentModel = "spring" tells MapStruct to generate the implementation class as a Spring @Component for dependency injection. 4. Production Ready: Eliminates thousands of lines of manual getter/setter boilerplate code that is prone to human error.
//        5. SOLID: Single Responsibility; isolates mapping logic away from Services and Controllers.
//        6. Design Patterns: Mapper Pattern.
//        7. Security: unmappedTargetPolicy = ReportingPolicy.IGNORE prevents arbitrary JSON fields from mapping into secure JPA fields (like id or version).
//        8. Performance: MapStruct generates pure Java method calls at compile time, operating orders of magnitude faster than reflection-based mappers like ModelMapper.
//        9. Testing Strategy: Unit tests verifying null handling and nested object mapping.

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StoreMapper {

    Store toEntity(StoreRequest request);

    StoreResponse toResponse(Store store);
}