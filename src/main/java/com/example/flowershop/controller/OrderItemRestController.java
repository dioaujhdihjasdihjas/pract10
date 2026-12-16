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
@RequestMapping("/api/order-items")
@Tag(name="Позиции заказов",description="CRUD позиций заказов в базе данных FlowerShop")
@SecurityRequirement(name="bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode="400",description="Неверный формат или значения данных",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="401",description="Требуется действующий JWT",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="403",description="Недостаточно прав",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="404",description="Запись или связанная сущность не найдена",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="409",description="Дубликат или конфликт связей в базе",content=@Content(schema=@Schema(implementation=ApiError.class)))
})
public class OrderItemRestController {
    private final ApiDataService api;
    public OrderItemRestController(ApiDataService api) { this.api=api; }

    @GetMapping
    @Operation(summary="Получить список позиций заказов",description="Доступно администратору. Возвращает данные из базы.")
    @ApiResponse(responseCode="200",description="Список получен")
    public List<OrderItemResponse> all() { return api.listOrderItems(); }

    @GetMapping("/{id}")
    @Operation(summary="Получить позицию заказа по ID",description="Возвращает одну запись. Для отсутствующего ID возвращается 404.")
    @ApiResponse(responseCode="200",description="Запись найдена")
    public OrderItemResponse one(@Parameter(description="Положительный ID записи",example="1") @PathVariable @Positive Long id) {
        return api.orderItem(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Создать позицию заказа",description="Добавляет позицию и пересчитывает сумму заказа.")
    @ApiResponse(responseCode="201",description="Запись создана")
    public OrderItemResponse create(@Valid @RequestBody OrderItemRequest request) {
        return api.createOrderItem(request);
    }

    @PutMapping("/{id}")
    @Operation(summary="Изменить позицию заказа",description="Обновляет позицию и сумму заказа; orderId не меняется. Несуществующий ID даёт 404.")
    @ApiResponse(responseCode="200",description="Запись обновлена")
    public OrderItemResponse update(@Parameter(description="ID изменяемой записи",example="1") @PathVariable @Positive Long id,
                            @Valid @RequestBody OrderItemRequest request) {
        return api.updateOrderItem(id,request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary="Удалить позицию заказа",description="Удаляет запись. При блокирующих связях возвращает 409; при отсутствии записи — 404.")
    @ApiResponse(responseCode="204",description="Запись удалена",content=@Content)
    public void delete(@Parameter(description="ID удаляемой записи",example="1") @PathVariable @Positive Long id) {
        api.deleteOrderItem(id);
    }
}
