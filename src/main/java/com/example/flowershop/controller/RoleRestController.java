package com.example.flowershop.controller;
import com.example.flowershop.model.RoleModel; import com.example.flowershop.service.RoleService; import io.swagger.v3.oas.annotations.tags.Tag; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/roles") @Tag(name="Роли",description="CRUD ролей") public class RoleRestController extends BaseApiController<RoleModel>{private final RoleService service;public RoleRestController(RoleService service){this.service=service;}protected RoleService service(){return service;}}
