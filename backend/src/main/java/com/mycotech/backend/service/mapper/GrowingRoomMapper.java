package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.GrowingRoom;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link GrowingRoom} and its DTO {@link GrowingRoomDTO}.
 */
@Mapper(componentModel = "spring")
public interface GrowingRoomMapper extends EntityMapper<GrowingRoomDTO, GrowingRoom> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    GrowingRoomDTO toDto(GrowingRoom s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
