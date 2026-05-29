package com.user.controller;

import com.user.entity.User;
import com.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    }

    @GetMapping("/by-username/{username}")
    public User getUser(@PathVariable String username) {
        return userService.getByUsername(username);
    }
}