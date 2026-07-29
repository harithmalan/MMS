package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.Supplier;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.SupplierDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Supplier} and its DTO {@link SupplierDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupplierMapper extends EntityMapper<SupplierDTO, Supplier> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    SupplierDTO toDto(Supplier s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
