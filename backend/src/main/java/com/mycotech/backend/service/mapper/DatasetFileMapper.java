package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.DatasetFile;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.DatasetFileDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DatasetFile} and its DTO {@link DatasetFileDTO}.
 */
@Mapper(componentModel = "spring")
public interface DatasetFileMapper extends EntityMapper<DatasetFileDTO, DatasetFile> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "uploadedBy", source = "uploadedBy", qualifiedByName = "userLogin")
    DatasetFileDTO toDto(DatasetFile s);

    @Named("farmName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    FarmDTO toDtoFarmName(Farm farm);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
