package com.example.flowershop.service;
import com.example.flowershop.model.RoleModel; import com.example.flowershop.repository.RoleRepository; import org.springframework.stereotype.Service;
@Service public class RoleService extends BaseService<RoleModel>{public RoleService(RoleRepository r){super(r);}}
