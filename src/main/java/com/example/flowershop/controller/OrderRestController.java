package com.example.flowershop.controller;

import com.example.flowershop.api.ApiDtos.*;
import com.example.flowershop.service.ApiDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name="Заказы",description="CRUD заказов в базе данных FlowerShop")
@SecurityRequirement(name="bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode="400",description="Неверный формат или значения данных",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="401",description="Требуется действующий JWT",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="403",description="Недостаточно прав",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="404",description="Запись или связанная сущность не найдена",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="409",description="Дубликат или конфликт связей в базе",content=@Content(schema=@Schema(implementation=ApiError.class)))
})
public class OrderRestController {
    private final ApiDataService api;
    public OrderRestController(ApiDataService api) { this.api=api; }

    @GetMapping
    @Operation(summary="Получить список заказов",description="Доступно администратору. Возвращает данные из базы.")
    @ApiResponse(responseCode="200",description="Список получен")
    public List<OrderResponse> all() { return api.listOrders(); }

    @GetMapping("/{id}")
    @Operation(summary="Получить заказ по ID",description="Возвращает одну запись. Для отсутствующего ID возвращается 404.")
    @ApiResponse(responseCode="200",description="Запись найдена")
    public OrderResponse one(@Parameter(description="Положительный ID записи",example="1") @PathVariable @Positive Long id) {
        return api.order(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Создать заказ",description="Создаёт запись заказа. Дата задаётся сервером, сумма вычисляется по позициям. Для оформления корзины используйте checkout.")
    @ApiResponse(responseCode="201",description="Запись создана")
    public OrderResponse create(@Valid @RequestBody OrderRequest request) {
        return api.createOrder(request);
    }

    @PutMapping("/{id}")
    @Operation(summary="Изменить заказ",description="Обновляет существующую запись после проверки данных. Несуществующий ID даёт 404.")
    @ApiResponse(responseCode="200",description="Запись обновлена")
    public OrderResponse update(@Parameter(description="ID изменяемой записи",example="1") @PathVariable @Positive Long id,
                            @Valid @RequestBody OrderRequest request) {
        return api.updateOrder(id,request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary="Удалить заказ",description="Удаляет запись. При блокирующих связях возвращает 409; при отсутствии записи — 404.")
    @ApiResponse(responseCode="204",description="Запись удалена",content=@Content)
    public void delete(@Parameter(description="ID удаляемой записи",example="1") @PathVariable @Positive Long id) {
        api.deleteOrder(id);
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Оформить заказ из корзины",description="Покупатель оформляет свою корзину; администратор может указать username. Проверяет остатки, списывает товары, сохраняет заказ и очищает корзину.")
    @ApiResponse(responseCode="201",description="Заказ оформлен")
    public OrderResponse checkout(org.springframework.security.core.Authentication authentication,
            @Parameter(description="Необязательный логин покупателя; чужую корзину может оформить только администратор")
            @RequestParam(required=false) String username) {
        return api.checkout(authentication,username);
    }
}
