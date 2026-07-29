package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.DistributionTrip;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.service.dto.DistributionTripDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DistributionTrip} and its DTO {@link DistributionTripDTO}.
 */
@Mapper(componentModel = "spring")
public interface DistributionTripMapper extends EntityMapper<DistributionTripDTO, DistributionTrip> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    DistributionTripDTO toDto(DistributionTrip s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
