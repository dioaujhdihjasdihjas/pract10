package com.example.flowershop.service;

import com.example.flowershop.model.*;
import com.example.flowershop.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class CartService extends BaseService<CartModel> {
    private final CartRepository carts; private final CartItemRepository items; private final ProductService products; private final UserService users;
    public CartService(CartRepository carts, CartItemRepository items, ProductService products, UserService users){super(carts);this.carts=carts;this.items=items;this.products=products;this.users=users;}
    public CartModel getOrCreate(String username){
        return carts.findByUserUsername(username).orElseGet(() -> { CartModel c=new CartModel(); c.setUser(users.byUsername(username).orElseThrow()); return carts.save(c); });
    }
    public void add(String username, Long productId, int quantity){
        if(quantity<1) throw new IllegalArgumentException("Количество должно быть не меньше 1");
        CartModel cart=getOrCreate(username); ProductModel product=products.findById(productId);
        if(product.getQuantity()<quantity) throw new IllegalArgumentException("Недостаточно товара на складе");
        Optional<CartItemModel> existing=items.findByCartIdAndProductId(cart.getId(), productId);
        CartItemModel item=existing.orElseGet(() -> {CartItemModel i=new CartItemModel();i.setCart(cart);i.setProduct(product);i.setQuantity(0);return i;});
        int newQty=item.getQuantity()+quantity; if(newQty>product.getQuantity()) throw new IllegalArgumentException("Недостаточно товара на складе");
        item.setQuantity(newQty); items.save(item);
    }
    public void remove(String username, Long itemId){
        CartItemModel item=items.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Позиция не найдена"));
        if(!item.getCart().getUser().getUsername().equals(username)) {
            throw new org.springframework.security.access.AccessDeniedException("Чужая корзина");
        }
        item.getCart().getItems().remove(item);
    }
    public void clear(CartModel cart){cart.getItems().clear();}
}
