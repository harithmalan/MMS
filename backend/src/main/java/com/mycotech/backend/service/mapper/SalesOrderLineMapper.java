package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Product;
import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.domain.SalesOrderLine;
import com.mycotech.backend.service.dto.ProductDTO;
import com.mycotech.backend.service.dto.SalesOrderDTO;
import com.mycotech.backend.service.dto.SalesOrderLineDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link SalesOrderLine} and its DTO {@link SalesOrderLineDTO}.
 */
@Mapper(componentModel = "spring")
public interface SalesOrderLineMapper extends EntityMapper<SalesOrderLineDTO, SalesOrderLine> {
    @Mapping(target = "salesOrder", source = "salesOrder", qualifiedByName = "salesOrderOrderNumber")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    SalesOrderLineDTO toDto(SalesOrderLine s);

    @Named("salesOrderOrderNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "orderNumber", source = "orderNumber")
    SalesOrderDTO toDtoSalesOrderOrderNumber(SalesOrder salesOrder);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);
}
