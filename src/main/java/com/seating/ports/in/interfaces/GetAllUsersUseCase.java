package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.user.admin.UserDto;
import com.seating.ports.in.query.GetAllUsersQuery;
import org.springframework.data.domain.Page;

public interface GetAllUsersUseCase {
    Page<UserDto> getAllUsers(GetAllUsersQuery query);
}
