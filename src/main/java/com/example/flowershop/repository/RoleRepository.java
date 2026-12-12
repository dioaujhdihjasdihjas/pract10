package com.example.flowershop.repository;

import com.example.flowershop.model.RoleModel;
import java.util.Optional;

public interface RoleRepository extends BaseRepository<RoleModel> { Optional<RoleModel> findByName(String name); }
