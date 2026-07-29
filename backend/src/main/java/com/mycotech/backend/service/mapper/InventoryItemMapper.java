package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.InventoryItem;
import com.mycotech.backend.domain.Supplier;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.InventoryItemDTO;
import com.mycotech.backend.service.dto.SupplierDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link InventoryItem} and its DTO {@link InventoryItemDTO}.
 */
@Mapper(componentModel = "spring")
public interface InventoryItemMapper extends EntityMapper<InventoryItemDTO, InventoryItem> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "supplier", source = "supplier", qualifiedByName = "supplierName")
    InventoryItemDTO toDto(InventoryItem s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("supplierName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    SupplierDTO toDtoSupplierName(Supplier supplier);
}
