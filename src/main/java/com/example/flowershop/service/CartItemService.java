package com.example.flowershop.service;
import com.example.flowershop.model.CartItemModel; import com.example.flowershop.repository.CartItemRepository; import org.springframework.stereotype.Service;
@Service public class CartItemService extends BaseService<CartItemModel>{public CartItemService(CartItemRepository r){super(r);}}
