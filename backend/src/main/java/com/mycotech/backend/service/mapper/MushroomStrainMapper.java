package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.MushroomStrain;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.MushroomStrainDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link MushroomStrain} and its DTO {@link MushroomStrainDTO}.
 */
@Mapper(componentModel = "spring")
public interface MushroomStrainMapper extends EntityMapper<MushroomStrainDTO, MushroomStrain> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    MushroomStrainDTO toDto(MushroomStrain s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
