package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Customer;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.service.dto.CustomerDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Customer} and its DTO {@link CustomerDTO}.
 */
@Mapper(componentModel = "spring")
public interface CustomerMapper extends EntityMapper<CustomerDTO, Customer> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    CustomerDTO toDto(Customer s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);
}
