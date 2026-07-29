package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Customer;
import com.mycotech.backend.domain.DeliveryStop;
import com.mycotech.backend.domain.DistributionTrip;
import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.service.dto.CustomerDTO;
import com.mycotech.backend.service.dto.DeliveryStopDTO;
import com.mycotech.backend.service.dto.DistributionTripDTO;
import com.mycotech.backend.service.dto.SalesOrderDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DeliveryStop} and its DTO {@link DeliveryStopDTO}.
 */
@Mapper(componentModel = "spring")
public interface DeliveryStopMapper extends EntityMapper<DeliveryStopDTO, DeliveryStop> {
    @Mapping(target = "trip", source = "trip", qualifiedByName = "distributionTripTripCode")
    @Mapping(target = "salesOrder", source = "salesOrder", qualifiedByName = "salesOrderOrderNumber")
    @Mapping(target = "customer", source = "customer", qualifiedByName = "customerName")
    DeliveryStopDTO toDto(DeliveryStop s);

    @Named("distributionTripTripCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "tripCode", source = "tripCode")
    DistributionTripDTO toDtoDistributionTripTripCode(DistributionTrip distributionTrip);

    @Named("salesOrderOrderNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "orderNumber", source = "orderNumber")
    SalesOrderDTO toDtoSalesOrderOrderNumber(SalesOrder salesOrder);

    @Named("customerName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CustomerDTO toDtoCustomerName(Customer customer);
}
