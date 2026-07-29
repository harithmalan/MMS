package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.AppNotification;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.service.dto.AppNotificationDTO;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AppNotification} and its DTO {@link AppNotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface AppNotificationMapper extends EntityMapper<AppNotificationDTO, AppNotification> {
    @Mapping(target = "farm", source = "farm", qualifiedByName = "farmName")
    @Mapping(target = "recipient", source = "recipient", qualifiedByName = "userLogin")
    AppNotificationDTO toDto(AppNotification s);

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
