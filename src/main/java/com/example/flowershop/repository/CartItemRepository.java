package com.example.flowershop.repository;

import com.example.flowershop.model.CartItemModel;
import java.util.Optional;

public interface CartItemRepository extends BaseRepository<CartItemModel> {
    Optional<CartItemModel> findByCartIdAndProductId(Long cartId, Long productId);
}
