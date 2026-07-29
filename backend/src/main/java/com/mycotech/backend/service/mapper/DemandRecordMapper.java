package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.DemandRecord;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.Product;
import com.mycotech.backend.service.dto.DemandRecordDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandRecord} and its DTO {@link DemandRecordDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandRecordMapper extends EntityMapper<DemandRecordDTO, DemandRecord> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    DemandRecordDTO toDto(DemandRecord s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
