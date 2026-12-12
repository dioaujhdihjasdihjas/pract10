package com.example.flowershop.controller;
import com.example.flowershop.model.Identifiable; import com.example.flowershop.service.BaseService; import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.Parameter; import io.swagger.v3.oas.annotations.responses.*; import jakarta.validation.Valid; import org.springframework.beans.BeanUtils; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.util.List;
public abstract class BaseApiController<T extends Identifiable>{
 protected abstract BaseService<T> service();
 @GetMapping @Operation(summary="Получить все записи") public List<T> findAll(){return service().findAll();}
 @GetMapping("/{id}") @Operation(summary="Найти запись по ID") @ApiResponses({@ApiResponse(responseCode="200",description="Запись найдена"),@ApiResponse(responseCode="404",description="Запись не найдена")}) public T findById(@Parameter(description="ID записи") @PathVariable Long id){return service().findById(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Создать запись") public T create(@Valid @RequestBody T entity){return service().save(entity);}
 @PutMapping("/{id}") @Operation(summary="Изменить запись") public T update(@PathVariable Long id,@Valid @RequestBody T entity){T saved=service().findById(id);BeanUtils.copyProperties(entity,saved,"id");return service().save(saved);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Удалить запись") public void delete(@PathVariable Long id){service().delete(id);}
}
