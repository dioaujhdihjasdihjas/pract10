package com.example.flowershop.repository;

import com.example.flowershop.model.OrderModel;
import java.util.List;

public interface OrderRepository extends BaseRepository<OrderModel> {
    List<OrderModel> findByUserUsernameOrderByCreatedAtDesc(String username);
}
