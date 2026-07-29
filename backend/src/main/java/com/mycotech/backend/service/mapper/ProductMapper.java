package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.Product;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.ProductDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Product} and its DTO {@link ProductDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper extends EntityMapper<ProductDTO, Product> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    ProductDTO toDto(Product s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
