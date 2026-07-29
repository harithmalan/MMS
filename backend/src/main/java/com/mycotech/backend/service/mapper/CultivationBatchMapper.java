package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.GrowingRoom;
import com.mycotech.backend.domain.MushroomStrain;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
import com.mycotech.backend.service.dto.MushroomStrainDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link CultivationBatch} and its DTO {@link CultivationBatchDTO}.
 */
@Mapper(componentModel = "spring")
public interface CultivationBatchMapper extends EntityMapper<CultivationBatchDTO, CultivationBatch> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "room", source = "room", qualifiedByName = "growingRoomName")
    @Mapping(target = "strain", source = "strain", qualifiedByName = "mushroomStrainName")
    CultivationBatchDTO toDto(CultivationBatch s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("growingRoomName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    GrowingRoomDTO toDtoGrowingRoomName(GrowingRoom growingRoom);

    @Named("mushroomStrainName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    MushroomStrainDTO toDtoMushroomStrainName(MushroomStrain mushroomStrain);
}
