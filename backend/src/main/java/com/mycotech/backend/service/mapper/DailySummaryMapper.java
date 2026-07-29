package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.DailySummary;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.service.dto.DailySummaryDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DailySummary} and its DTO {@link DailySummaryDTO}.
 */
@Mapper(componentModel = "spring")
public interface DailySummaryMapper extends EntityMapper<DailySummaryDTO, DailySummary> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    DailySummaryDTO toDto(DailySummary s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
