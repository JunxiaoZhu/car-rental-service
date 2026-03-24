package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.entity.User;
import com.rental.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keywords != null && !keywords.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keywords)
                    .or().like(User::getRealName, keywords)
                    .or().like(User::getPhone, keywords));
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(User::getStatus, status);
        }

        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageObj = new Page<>(page, size);
        Page<User> result = userService.page(pageObj, wrapper);

        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping
    public Result<User> saveUser(@RequestBody User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userService.count(wrapper) > 0) {
            return Result.error("用户名已存在");
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userService.save(user);
        user.setPassword(null);
        return Result.success("用户添加成功", user);
    }

    @PutMapping
    public Result<User> updateUser(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        User exist = userService.getById(user.getId());
        if (exist == null) {
            return Result.error("用户不存在");
        }
        // 如果前端未传或留空密码，则保持原密码不变
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(exist.getPassword());
        }
        user.setUpdateTime(LocalDateTime.now());
        userService.updateById(user);
        user.setPassword(null);
        return Result.success("用户更新成功", user);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success("用户删除成功", true);
        }
        return Result.error("用户删除失败");
    }

    @PostMapping("/login")
    public Result<User> login(@RequestBody User loginUser) {
        User user = userService.findByUsername(loginUser.getUsername());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (!user.getPassword().equals(loginUser.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            return Result.error("账号已被禁用");
        }
        user.setPassword(null);
        return Result.success("登录成功", user);
    }
}
