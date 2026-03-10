package com.example.shardingsphere.controller;

import com.example.shardingsphere.entity.User;
import com.example.shardingsphere.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public String addUser(@RequestBody User user) {
        userService.save(user);
        return "添加成功，ID: " + user.getId();
    }

    @GetMapping("/list")
    public List<User> listUsers() {
        return userService.list();
    }

    @GetMapping("/get/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping("/search")
    public List<User> searchByIdCard(@RequestParam String idCard) {
        return userService.lambdaQuery()
                .eq(User::getIdCard, idCard)
                .list();
    }

}