package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Customer;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.service.dto.CustomerDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.SalesOrderDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SalesOrder} and its DTO {@link SalesOrderDTO}.
 */
@Mapper(componentModel = "spring")
public interface SalesOrderMapper extends EntityMapper<SalesOrderDTO, SalesOrder> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "customer", source = "customer", qualifiedByName = "customerName")
    SalesOrderDTO toDto(SalesOrder s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("customerName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CustomerDTO toDtoCustomerName(Customer customer);
}
