package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.FarmMember;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.FarmMemberDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link FarmMember} and its DTO {@link FarmMemberDTO}.
 */
@Mapper(componentModel = "spring")
public interface FarmMemberMapper extends EntityMapper<FarmMemberDTO, FarmMember> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    FarmMemberDTO toDto(FarmMember s);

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
