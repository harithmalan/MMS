package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.HarvestRecord;
import com.mycotech.backend.domain.Product;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.HarvestRecordDTO;
import com.mycotech.backend.service.dto.ProductDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link HarvestRecord} and its DTO {@link HarvestRecordDTO}.
 */
@Mapper(componentModel = "spring")
public interface HarvestRecordMapper extends EntityMapper<HarvestRecordDTO, HarvestRecord> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "batch", source = "batch", qualifiedByName = "cultivationBatchCode")
    @Mapping(target = "product", source = "product", qualifiedByName = "productName")
    @Mapping(target = "recordedBy", source = "recordedBy", qualifiedByName = "userLogin")
    HarvestRecordDTO toDto(HarvestRecord s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("cultivationBatchCode")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    CultivationBatchDTO toDtoCultivationBatchCode(CultivationBatch cultivationBatch);

    @Named("productName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProductDTO toDtoProductName(Product product);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
