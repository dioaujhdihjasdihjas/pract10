package com.example.flowershop.repository;

import com.example.flowershop.model.UserModel;
import java.util.Optional;

public interface UserRepository extends BaseRepository<UserModel> {
    Optional<UserModel> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
