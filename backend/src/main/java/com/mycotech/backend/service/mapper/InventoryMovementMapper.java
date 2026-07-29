package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.InventoryItem;
import com.mycotech.backend.domain.InventoryMovement;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.InventoryItemDTO;
import com.mycotech.backend.service.dto.InventoryMovementDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link InventoryMovement} and its DTO {@link InventoryMovementDTO}.
 */
@Mapper(componentModel = "spring")
public interface InventoryMovementMapper extends EntityMapper<InventoryMovementDTO, InventoryMovement> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "item", source = "item", qualifiedByName = "inventoryItemName")
    @Mapping(target = "batch", source = "batch", qualifiedByName = "cultivationBatchCode")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userLogin")
    InventoryMovementDTO toDto(InventoryMovement s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("inventoryItemName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    InventoryItemDTO toDtoInventoryItemName(InventoryItem inventoryItem);

    @Named("cultivationBatchCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    CultivationBatchDTO toDtoCultivationBatchCode(CultivationBatch cultivationBatch);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
