package com.example.flowershop.repository;

import com.example.flowershop.model.CartModel;
import java.util.Optional;

public interface CartRepository extends BaseRepository<CartModel> {
    Optional<CartModel> findByUserUsername(String username);
}
