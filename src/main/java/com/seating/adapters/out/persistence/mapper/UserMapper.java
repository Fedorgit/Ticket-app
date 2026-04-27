package com.seating.adapters.out.persistence.mapper;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.adapters.out.persistence.entity.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    @Mapping(target = "role", source = "role.name")
    com.seating.adapters.out.dto.user.admin.UserDto toAdminDto(User user);
}