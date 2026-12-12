package com.example.flowershop.controller;
import com.example.flowershop.model.UserModel;
import com.example.flowershop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserService users;
    public AuthController(UserService users) { this.users = users; }

    @InitBinder("user")
    void registrationFields(WebDataBinder binder) {
        binder.setAllowedFields("username", "email", "password");
    }

    @GetMapping("/register")
    String form(Model model) {
        model.addAttribute("user", new UserModel());
        return "register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("user") UserModel user, BindingResult result) {
        if (result.hasErrors()) return "register";
        try {
            users.register(user);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            result.reject("register", e.getMessage());
            return "register";
        }
    }
}
