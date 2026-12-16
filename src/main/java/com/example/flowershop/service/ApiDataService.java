package com.example.flowershop.service;

import com.example.flowershop.api.ApiDtos.*;
import com.example.flowershop.exception.ApiConflictException;
import com.example.flowershop.exception.ResourceNotFoundException;
import com.example.flowershop.model.*;
import com.example.flowershop.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ApiDataService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final RoleRepository roles;
    private final UserRepository users;
    private final CartRepository carts;
    private final CartItemRepository cartItems;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final UserService registration;
    private final OrderService checkout;
    private final PasswordEncoder passwords;

    public ApiDataService(ProductRepository products, CategoryRepository categories, RoleRepository roles,
                          UserRepository users, CartRepository carts, CartItemRepository cartItems,
                          OrderRepository orders, OrderItemRepository orderItems, UserService registration,
                          OrderService checkout, PasswordEncoder passwords) {
        this.products=products; this.categories=categories; this.roles=roles; this.users=users;
        this.carts=carts; this.cartItems=cartItems; this.orders=orders; this.orderItems=orderItems;
        this.registration=registration; this.checkout=checkout; this.passwords=passwords;
    }

    private <T extends Identifiable> T required(BaseRepository<T> repository, Long id, String label) {
        return repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(label+" с ID "+id+" не найдена"));
    }

    private void unique(Optional<? extends Identifiable> existing, Long id, String label) {
        if (existing.isPresent() && !Objects.equals(existing.get().getId(),id)) {
            throw new ApiConflictException(label+" уже существует");
        }
    }

    @Transactional(readOnly=true)
    public List<ProductResponse> listProducts(String q) {
        return (q==null ? products.findAll() : products.findByNameContainingIgnoreCase(q)).stream()
                .map(this::productView).toList();
    }
    @Transactional(readOnly=true)
    public ProductResponse product(Long id) { return productView(required(products,id,"Товар")); }
    public ProductResponse createProduct(ProductRequest request) {
        return saveProduct(new ProductModel(),request);
    }
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        return saveProduct(required(products,id,"Товар"),request);
    }
    private ProductResponse saveProduct(ProductModel product, ProductRequest request) {
        String name=request.name().strip();
        unique(products.findByName(name),product.getId(),"Товар с таким названием");
        product.setName(name); product.setDescription(request.description().strip());
        product.setPrice(request.price()); product.setQuantity(request.quantity());
        product.setCategory(required(categories,request.categoryId(),"Категория"));
        return productView(products.saveAndFlush(product));
    }
    public void deleteProduct(Long id) { products.delete(required(products,id,"Товар")); products.flush(); }

    @Transactional(readOnly=true)
    public List<CategoryResponse> listCategories() { return categories.findAll().stream().map(this::categoryView).toList(); }
    @Transactional(readOnly=true)
    public CategoryResponse category(Long id) { return categoryView(required(categories,id,"Категория")); }
    public CategoryResponse createCategory(CategoryRequest request) { return saveCategory(new CategoryModel(),request); }
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        return saveCategory(required(categories,id,"Категория"),request);
    }
    private CategoryResponse saveCategory(CategoryModel category, CategoryRequest request) {
        String name=request.name().strip();
        unique(categories.findByName(name),category.getId(),"Категория с таким названием");
        category.setName(name);
        return categoryView(categories.saveAndFlush(category));
    }
    public void deleteCategory(Long id) { categories.delete(required(categories,id,"Категория")); categories.flush(); }

    @Transactional(readOnly=true)
    public List<RoleResponse> listRoles() { return roles.findAll().stream().map(this::roleView).toList(); }
    @Transactional(readOnly=true)
    public RoleResponse role(Long id) { return roleView(required(roles,id,"Роль")); }
    public RoleResponse createRole(RoleRequest request) { return saveRole(new RoleModel(),request); }
    public RoleResponse updateRole(Long id, RoleRequest request) { return saveRole(required(roles,id,"Роль"),request); }
    private RoleResponse saveRole(RoleModel role, RoleRequest request) {
        String name=request.name().strip();
        if (role.getId()!=null && Set.of("ROLE_USER","ROLE_MANAGER","ROLE_ADMIN").contains(role.getName())
                && !role.getName().equals(name)) throw new ApiConflictException("Системную роль нельзя переименовать");
        unique(roles.findByName(name),role.getId(),"Роль с таким именем");
        role.setName(name);
        return roleView(roles.saveAndFlush(role));
    }
    public void deleteRole(Long id) {
        RoleModel role=required(roles,id,"Роль");
        if (Set.of("ROLE_USER","ROLE_MANAGER","ROLE_ADMIN").contains(role.getName())) {
            throw new ApiConflictException("Системную роль нельзя удалить");
        }
        roles.delete(role); roles.flush();
    }

    @Transactional(readOnly=true)
    public List<UserResponse> listUsers() { return users.findAll().stream().map(this::userView).toList(); }
    @Transactional(readOnly=true)
    public UserResponse user(Long id) { return userView(required(users,id,"Учётная запись")); }

    private void checkUserUnique(UserModel user, String username, String email) {
        if ((!username.equals(user.getUsername()) && users.existsByUsername(username))
                || (!email.equals(user.getEmail()) && users.existsByEmail(email))) {
            throw new ApiConflictException("Пользователь с таким логином или email уже существует");
        }
    }
    private Set<RoleModel> resolveRoles(Set<Long> ids) {
        if (ids==null) return new HashSet<>(Set.of(roles.findByName("ROLE_USER").orElseThrow()));
        return ids.stream().map(id -> required(roles,id,"Роль")).collect(Collectors.toCollection(HashSet::new));
    }
    public UserResponse register(RegisterRequest request) {
        UserModel user=new UserModel();
        checkUserUnique(user,request.username(),request.email());
        user.setUsername(request.username()); user.setEmail(request.email()); user.setPassword(request.password());
        return userView(registration.register(user));
    }
    public UserResponse createUser(UserCreateRequest request) {
        UserModel user=new UserModel();
        checkUserUnique(user,request.username(),request.email());
        user.setUsername(request.username()); user.setEmail(request.email());
        user.setPassword(passwords.encode(request.password())); user.setRoles(resolveRoles(request.roleIds()));
        return userView(users.saveAndFlush(user));
    }
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        UserModel user=required(users,id,"Учётная запись");
        checkUserUnique(user,request.username(),request.email());
        user.setUsername(request.username()); user.setEmail(request.email());
        if (request.password()!=null) user.setPassword(passwords.encode(request.password()));
        if (request.roleIds()!=null) user.setRoles(resolveRoles(request.roleIds()));
        return userView(users.saveAndFlush(user));
    }
    public void deleteUser(Long id) { users.delete(required(users,id,"Учётная запись")); users.flush(); }

    @Transactional(readOnly=true)
    public List<CartResponse> listCarts() { return carts.findAll().stream().map(this::cartView).toList(); }
    @Transactional(readOnly=true)
    public CartResponse cart(Long id) { return cartView(required(carts,id,"Корзина")); }
    public CartResponse createCart(CartRequest request) { return saveCart(new CartModel(),request); }
    public CartResponse updateCart(Long id, CartRequest request) { return saveCart(required(carts,id,"Корзина"),request); }
    private CartResponse saveCart(CartModel cart, CartRequest request) {
        UserModel user=required(users,request.userId(),"Учётная запись");
        unique(carts.findByUserUsername(user.getUsername()),cart.getId(),"Корзина этого пользователя");
        cart.setUser(user);
        return cartView(carts.saveAndFlush(cart));
    }
    public void deleteCart(Long id) { carts.delete(required(carts,id,"Корзина")); carts.flush(); }

    @Transactional(readOnly=true)
    public List<CartItemResponse> listCartItems() { return cartItems.findAll().stream().map(this::cartItemView).toList(); }
    @Transactional(readOnly=true)
    public CartItemResponse cartItem(Long id) { return cartItemView(required(cartItems,id,"Позиция корзины")); }
    public CartItemResponse createCartItem(CartItemRequest request) {
        return saveCartItem(new CartItemModel(),request);
    }
    public CartItemResponse updateCartItem(Long id, CartItemRequest request) {
        return saveCartItem(required(cartItems,id,"Позиция корзины"),request);
    }
    private CartItemResponse saveCartItem(CartItemModel item, CartItemRequest request) {
        CartModel cart=required(carts,request.cartId(),"Корзина");
        ProductModel product=required(products,request.productId(),"Товар");
        if (item.getId()!=null && !item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Для переноса позиции удалите её и создайте в другой корзине");
        }
        unique(cartItems.findByCartIdAndProductId(cart.getId(),product.getId()),item.getId(),
                "Позиция этого товара в корзине");
        if (request.quantity()>product.getQuantity()) throw new IllegalArgumentException("Недостаточно товара на складе");
        item.setCart(cart); item.setProduct(product); item.setQuantity(request.quantity());
        return cartItemView(cartItems.saveAndFlush(item));
    }
    public void deleteCartItem(Long id) {
        CartItemModel item=required(cartItems,id,"Позиция корзины");
        item.getCart().getItems().remove(item);
        cartItems.flush();
    }

    @Transactional(readOnly=true)
    public List<OrderResponse> listOrders() { return orders.findAll().stream().map(this::orderView).toList(); }
    @Transactional(readOnly=true)
    public OrderResponse order(Long id) { return orderView(required(orders,id,"Запись заказа")); }
    public OrderResponse createOrder(OrderRequest request) {
        OrderModel order=new OrderModel(); order.setCreatedAt(LocalDateTime.now());
        return saveOrder(order,request);
    }
    public OrderResponse updateOrder(Long id, OrderRequest request) {
        return saveOrder(required(orders,id,"Запись заказа"),request);
    }
    private OrderResponse saveOrder(OrderModel order, OrderRequest request) {
        order.setUser(required(users,request.userId(),"Учётная запись")); order.setStatus(request.status());
        refreshTotal(order);
        return orderView(orders.saveAndFlush(order));
    }
    public void deleteOrder(Long id) { orders.delete(required(orders,id,"Запись заказа")); orders.flush(); }

    public OrderResponse checkout(Authentication authentication, String username) {
        String target=username==null ? authentication.getName() : username;
        boolean admin=authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!target.equals(authentication.getName()) && !admin) throw new AccessDeniedException("Чужая корзина");
        if (!users.existsByUsername(target)) throw new ResourceNotFoundException("Пользователь не найден");
        return orderView(checkout.checkout(target));
    }

    @Transactional(readOnly=true)
    public List<OrderItemResponse> listOrderItems() { return orderItems.findAll().stream().map(this::orderItemView).toList(); }
    @Transactional(readOnly=true)
    public OrderItemResponse orderItem(Long id) { return orderItemView(required(orderItems,id,"Позиция заказа")); }
    public OrderItemResponse createOrderItem(OrderItemRequest request) {
        return saveOrderItem(new OrderItemModel(),request);
    }
    public OrderItemResponse updateOrderItem(Long id, OrderItemRequest request) {
        return saveOrderItem(required(orderItems,id,"Позиция заказа"),request);
    }
    private OrderItemResponse saveOrderItem(OrderItemModel item, OrderItemRequest request) {
        OrderModel order=required(orders,request.orderId(),"Запись заказа");
        ProductModel product=required(products,request.productId(),"Товар");
        if (item.getId()!=null && !item.getOrder().getId().equals(order.getId())) {
            throw new IllegalArgumentException("Для переноса позиции удалите её и создайте в другом заказе");
        }
        boolean fresh=item.getId()==null;
        item.setOrder(order); item.setProduct(product); item.setQuantity(request.quantity()); item.setPrice(request.price());
        if (fresh) order.getItems().add(item);
        orderItems.saveAndFlush(item);
        refreshTotal(order); orders.saveAndFlush(order);
        return orderItemView(item);
    }
    public void deleteOrderItem(Long id) {
        OrderItemModel item=required(orderItems,id,"Позиция заказа");
        OrderModel order=item.getOrder();
        order.getItems().remove(item);
        refreshTotal(order); orders.saveAndFlush(order);
    }
    private void refreshTotal(OrderModel order) {
        order.setTotal(order.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO,BigDecimal::add));
    }

    private CategoryResponse categoryView(CategoryModel c) { return new CategoryResponse(c.getId(),c.getName()); }
    private RoleResponse roleView(RoleModel r) { return new RoleResponse(r.getId(),r.getName()); }
    private ProductResponse productView(ProductModel p) {
        return new ProductResponse(p.getId(),p.getName(),p.getDescription(),p.getPrice(),p.getQuantity(),
                categoryView(p.getCategory()),p.getImagePath());
    }
    private UserResponse userView(UserModel u) {
        return new UserResponse(u.getId(),u.getUsername(),u.getEmail(),
                u.getRoles().stream().map(this::roleView).collect(Collectors.toSet()));
    }
    private CartItemResponse cartItemView(CartItemModel i) {
        return new CartItemResponse(i.getId(),i.getCart().getId(),i.getProduct().getId(),i.getProduct().getName(),
                i.getQuantity(),i.getProduct().getPrice(),
                i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
    }
    private CartResponse cartView(CartModel c) {
        return new CartResponse(c.getId(),c.getUser().getId(),c.getUser().getUsername(),
                c.getItems().stream().map(this::cartItemView).toList(),c.getTotal());
    }
    private OrderItemResponse orderItemView(OrderItemModel i) {
        return new OrderItemResponse(i.getId(),i.getOrder().getId(),i.getProduct().getId(),i.getProduct().getName(),
                i.getQuantity(),i.getPrice(),i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
    }
    private OrderResponse orderView(OrderModel o) {
        return new OrderResponse(o.getId(),o.getUser().getId(),o.getUser().getUsername(),o.getCreatedAt(),
                o.getStatus(),o.getTotal(),o.getItems().stream().map(this::orderItemView).toList());
    }
}
