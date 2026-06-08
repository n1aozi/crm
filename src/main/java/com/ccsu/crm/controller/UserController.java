package com.ccsu.crm.controller;

import com.ccsu.crm.entity.SysUser;
import com.ccsu.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sysUsers")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public SysUser getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping
    public List<SysUser> listAll() {
        return userService.listAll();
    }

    @PostMapping("/insert")
    public boolean insert(@RequestBody SysUser user) {
        return userService.save(user);
    }

    @PutMapping("/{id}")
    public boolean updateById(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        return userService.updateById(user);
    }

    @DeleteMapping("/{id}")
    public boolean removeById(@PathVariable Long id) {
        return userService.removeById(id);
    }
}