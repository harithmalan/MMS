package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.CultivationLog;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.GrowingRoom;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.dto.CultivationLogDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CultivationLog} and its DTO {@link CultivationLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface CultivationLogMapper extends EntityMapper<CultivationLogDTO, CultivationLog> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "batch", source = "batch", qualifiedByName = "cultivationBatchCode")
    @Mapping(target = "room", source = "room", qualifiedByName = "growingRoomName")
    @Mapping(target = "createdBy", source = "createdBy", qualifiedByName = "userLogin")
    CultivationLogDTO toDto(CultivationLog s);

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

    @Named("growingRoomName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    GrowingRoomDTO toDtoGrowingRoomName(GrowingRoom growingRoom);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
