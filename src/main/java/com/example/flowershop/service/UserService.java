package com.example.flowershop.service;

import com.example.flowershop.model.*;
import com.example.flowershop.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService extends BaseService<UserModel>{
    private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder;
    public UserService(UserRepository u, RoleRepository r, PasswordEncoder e){super(u);users=u;roles=r;encoder=e;}
    public UserModel register(UserModel user){
        if(users.existsByUsername(user.getUsername())||users.existsByEmail(user.getEmail())) throw new IllegalArgumentException("Пользователь с таким логином или email уже существует");
        user.setId(null);
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRoles(new java.util.HashSet<>());
        user.getRoles().add(roles.findByName("ROLE_USER").orElseThrow()); return users.save(user);
    }
    public Optional<UserModel> byUsername(String username){return users.findByUsername(username);}
}
