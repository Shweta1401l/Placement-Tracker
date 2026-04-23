package com.placement.placement_tracker.controller;

import com.placement.placement_tracker.model.User;
import com.placement.placement_tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String registered,
                            Model model) {
        if (error != null)
            model.addAttribute("errorMsg", "Invalid email or password. Please try again.");
        if (logout != null)
            model.addAttribute("successMsg", "You've been signed out. See you soon!");
        if (registered != null)
            model.addAttribute("successMsg", "Account created! You can now sign in.");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {
        if (user.getName() == null || user.getName().isBlank()) {
            model.addAttribute("errorMsg", "Full name is required.");
            return "register";
        }
        if (userService.findByEmail(user.getEmail()) != null) {
            model.addAttribute("errorMsg", "An account with this email already exists.");
            return "register";
        }
        userService.registerUser(user);
        return "redirect:/login?registered";
    }
}