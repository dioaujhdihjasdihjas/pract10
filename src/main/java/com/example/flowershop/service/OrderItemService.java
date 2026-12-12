package com.example.flowershop.service;
import com.example.flowershop.model.OrderItemModel; import com.example.flowershop.repository.OrderItemRepository; import org.springframework.stereotype.Service;
@Service public class OrderItemService extends BaseService<OrderItemModel>{public OrderItemService(OrderItemRepository r){super(r);}}
