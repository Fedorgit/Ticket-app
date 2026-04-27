package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.user.UserDto;
import com.seating.ports.in.query.GetAllUsersQuery;
import org.springframework.data.domain.Page;

public interface AdminGetAllUsersUseCase {
    Page<UserDto> getAllUsers(GetAllUsersQuery query);
}