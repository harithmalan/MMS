package com.mycotech.backend.service.mapper;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.service.dto.FarmDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Farm} and its DTO {@link FarmDTO}.
 */
@Mapper(componentModel = "spring")
public interface FarmMapper extends EntityMapper<FarmDTO, Farm> {}
