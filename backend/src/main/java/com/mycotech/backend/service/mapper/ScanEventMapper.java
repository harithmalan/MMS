package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.InventoryItem;
import com.mycotech.backend.domain.ScanEvent;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.InventoryItemDTO;
import com.mycotech.backend.service.dto.ScanEventDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ScanEvent} and its DTO {@link ScanEventDTO}.
 */
@Mapper(componentModel = "spring")
public interface ScanEventMapper extends EntityMapper<ScanEventDTO, ScanEvent> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "batch", source = "batch", qualifiedByName = "cultivationBatchCode")
    @Mapping(target = "inventoryItem", source = "inventoryItem", qualifiedByName = "inventoryItemName")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userLogin")
    ScanEventDTO toDto(ScanEvent s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("cultivationBatchCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    CultivationBatchDTO toDtoCultivationBatchCode(CultivationBatch cultivationBatch);

    @Named("inventoryItemName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    InventoryItemDTO toDtoInventoryItemName(InventoryItem inventoryItem);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
