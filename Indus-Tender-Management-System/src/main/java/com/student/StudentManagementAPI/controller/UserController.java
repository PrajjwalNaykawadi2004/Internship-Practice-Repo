package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.User;
import com.student.StudentManagementAPI.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user)
    {
        return userService.updateUser(id, user);
    }

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id)
    {
        return userService.deleteUser(id);
    }

    @GetMapping("/page")
    public Page<User>getUsersWithPagination(
            @RequestParam int page,
            @RequestParam int size)
    {
        return userService.getUsersWithPagination(page, size);
    }

    @GetMapping("/sort/name")
    public List<User>sortByUsername()
    {
        return userService.sortByUsername();
    }

    @GetMapping("/sort/date")
    public List<User>sortByCreatedDate()
    {
        return userService.sortByCreatedDate();
    }

    @GetMapping("/search")
    public List<User> searchUser(
            @RequestParam String username)
    {
        return userService.searchByUsername(username);
    }

    @GetMapping("/status/{status}")
    public List<User> getByStatus(
            @PathVariable String status)
    {
        return userService.getByStatus(status);
    }
}
