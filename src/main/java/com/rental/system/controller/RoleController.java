package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.entity.Role;
import com.rental.system.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping
    public Result<PageResult<Role>> getRoleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keywords) {

        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (keywords != null && !keywords.isEmpty()) {
            wrapper.and(w -> w.like(Role::getRoleName, keywords)
                    .or().like(Role::getRoleCode, keywords));
        }

        wrapper.orderByDesc(Role::getCreateTime);

        Page<Role> pageObj = new Page<>(page, size);
        Page<Role> result = roleService.page(pageObj, wrapper);

        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/all")
    public Result<List<Role>> getAllRoles() {
        List<Role> list = roleService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    @PostMapping
    public Result<Role> saveRole(@RequestBody Role role) {
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        roleService.save(role);
        return Result.success("角色添加成功", role);
    }

    @PutMapping
    public Result<Role> updateRole(@RequestBody Role role) {
        if (role.getId() == null) {
            return Result.error("角色ID不能为空");
        }
        role.setUpdateTime(LocalDateTime.now());
        roleService.updateById(role);
        return Result.success("角色更新成功", roleService.getById(role.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRole(@PathVariable Long id) {
        boolean success = roleService.removeById(id);
        if (success) {
            return Result.success("角色删除成功", true);
        }
        return Result.error("角色删除失败");
    }

    /**
     * 获取角色的权限列表（以字符串列表形式返回）
     */
    @GetMapping("/{id}/permissions")
    public Result<List<String>> getRolePermissions(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        if (role.getPermissions() == null || role.getPermissions().isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        List<String> permissions = Arrays.stream(role.getPermissions().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        return Result.success(permissions);
    }

    /**
     * 更新角色的权限列表
     */
    @PutMapping("/{id}/permissions")
    public Result<Boolean> updateRolePermissions(@PathVariable Long id,
                                                 @RequestBody List<String> permissions) {
        Role role = roleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        String permString = permissions == null || permissions.isEmpty()
                ? ""
                : String.join(",", permissions);
        role.setPermissions(permString);
        role.setUpdateTime(LocalDateTime.now());
        roleService.updateById(role);
        return Result.success("权限更新成功", true);
    }
}
