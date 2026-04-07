package com.seating.ports.out;

import com.seating.adapters.out.persistence.entity.user.User;

public interface UserRepository {
    boolean exitsUser(String userUUID);
    void save(User user);
}
