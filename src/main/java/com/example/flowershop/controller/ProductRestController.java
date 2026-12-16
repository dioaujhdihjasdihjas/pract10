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
@RequestMapping("/api/products")
@Tag(name="Товары",description="CRUD товаров в базе данных FlowerShop")
@SecurityRequirement(name="bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode="400",description="Неверный формат или значения данных",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="401",description="Требуется действующий JWT",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="403",description="Недостаточно прав",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="404",description="Запись или связанная сущность не найдена",content=@Content(schema=@Schema(implementation=ApiError.class))),
    @ApiResponse(responseCode="409",description="Дубликат или конфликт связей в базе",content=@Content(schema=@Schema(implementation=ApiError.class)))
})
public class ProductRestController {
    private final ApiDataService api;
    public ProductRestController(ApiDataService api) { this.api=api; }

    @GetMapping
    @SecurityRequirements
    @Operation(summary="Получить список товаров",description="Доступно без авторизации. Возвращает данные из базы.")
    @ApiResponse(responseCode="200",description="Список получен")
    public List<ProductResponse> all(@Parameter(description="Поиск по части названия; без q возвращается весь каталог")
            @RequestParam(required=false) String q) { return api.listProducts(q); }

    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary="Получить товар по ID",description="Возвращает одну запись. Для отсутствующего ID возвращается 404.")
    @ApiResponse(responseCode="200",description="Запись найдена")
    public ProductResponse one(@Parameter(description="Положительный ID записи",example="1") @PathVariable @Positive Long id) {
        return api.product(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Создать товар",description="Проверяет данные и сохраняет запись в базе. Связанные сущности задаются их ID.")
    @ApiResponse(responseCode="201",description="Запись создана")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return api.createProduct(request);
    }

    @PutMapping("/{id}")
    @Operation(summary="Изменить товар",description="Обновляет существующую запись после проверки данных. Несуществующий ID даёт 404.")
    @ApiResponse(responseCode="200",description="Запись обновлена")
    public ProductResponse update(@Parameter(description="ID изменяемой записи",example="1") @PathVariable @Positive Long id,
                            @Valid @RequestBody ProductRequest request) {
        return api.updateProduct(id,request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary="Удалить товар",description="Удаляет запись. При блокирующих связях возвращает 409; при отсутствии записи — 404.")
    @ApiResponse(responseCode="204",description="Запись удалена",content=@Content)
    public void delete(@Parameter(description="ID удаляемой записи",example="1") @PathVariable @Positive Long id) {
        api.deleteProduct(id);
    }
}
