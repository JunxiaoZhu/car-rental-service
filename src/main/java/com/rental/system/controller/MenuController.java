package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rental.system.common.Result;
import com.rental.system.entity.Menu;
import com.rental.system.service.MenuService;
import com.rental.system.service.RoleService;
import com.rental.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/menus")
@CrossOrigin(origins = "*")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @GetMapping
    public Result<List<Menu>> getMenuList() {
        List<Menu> list = menuService.list();
        return Result.success(list);
    }

    @GetMapping("/tree")
    public Result<List<Menu>> getMenuTree() {
        // 仅返回启用状态的菜单
        List<Menu> allMenus = menuService.list(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getStatus, "ENABLED"));
        // Build tree structure with children
        List<Menu> rootMenus = allMenus.stream()
                .filter(m -> m.getParentId() == null || "0".equals(m.getParentId()))
                .collect(Collectors.toList());

        for (Menu root : rootMenus) {
            fillChildren(root, allMenus);
        }

        return Result.success(rootMenus);
    }

    @GetMapping("/{id}")
    public Result<Menu> getMenuById(@PathVariable Long id) {
        Menu menu = menuService.getById(id);
        if (menu == null) {
            return Result.error("菜单不存在");
        }
        return Result.success(menu);
    }

    @PostMapping
    public Result<Menu> saveMenu(@RequestBody Menu menu) {
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        menuService.save(menu);
        return Result.success("菜单添加成功", menu);
    }

    @PutMapping
    public Result<Menu> updateMenu(@RequestBody Menu menu) {
        if (menu.getId() == null) {
            return Result.error("菜单ID不能为空");
        }
        menu.setUpdateTime(LocalDateTime.now());
        menuService.updateById(menu);
        return Result.success("菜单更新成功", menuService.getById(menu.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteMenu(@PathVariable Long id) {
        // Check if has children
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getParentId, id.toString());
        if (menuService.count(wrapper) > 0) {
            return Result.error("该菜单有子菜单，无法删除");
        }
        boolean success = menuService.removeById(id);
        if (success) {
            return Result.success("菜单删除成功", true);
        }
        return Result.error("菜单删除失败");
    }

    /**
     * 递归填充子菜单
     */
    private void fillChildren(Menu parent, List<Menu> allMenus) {
        List<Menu> children = allMenus.stream()
                .filter(m -> parent.getId() != null
                        && parent.getId().toString().equals(m.getParentId()))
                .collect(Collectors.toList());
        if (!children.isEmpty()) {
            parent.setChildren(children);
            for (Menu child : children) {
                fillChildren(child, allMenus);
            }
        }
    }

    /**
     * 根据用户获取可见菜单树：
     * 1. 根据用户ID查用户及其角色编码
     * 2. 根据角色编码查角色权限字符串
     * 3. 使用角色权限中过滤菜单（menuCode 在权限集合中）
     * 4. 构建包含父级的菜单树
     * 管理员（role = ADMIN）默认拥有所有菜单权限
     */
    @GetMapping("/user/{userId}")
    public Result<List<Menu>> getUserMenus(@PathVariable Long userId) {
        com.rental.system.entity.User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 根据角色编码查询角色（管理员也走统一的权限/菜单过滤逻辑）
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.rental.system.entity.Role> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(com.rental.system.entity.Role::getRoleCode, user.getRole());
        com.rental.system.entity.Role role = roleService.getOne(wrapper);
        if (role == null || role.getPermissions() == null || role.getPermissions().isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        Set<String> permSet = Arrays.stream(role.getPermissions().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        // 只考虑启用状态的菜单
        List<Menu> allMenus = menuService.list(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getStatus, "ENABLED"));

        // 计算有权限的菜单 ID（包含父级）
        Set<Long> allowedIds = new HashSet<>();
        Map<Long, Menu> menuMap = allMenus.stream()
                .filter(m -> m.getId() != null)
                .collect(Collectors.toMap(Menu::getId, m -> m));

        for (Menu menu : allMenus) {
            if (menu.getMenuCode() != null && permSet.contains(menu.getMenuCode())) {
                addWithParents(menu, menuMap, allowedIds);
            }
        }

        // 过滤菜单
        List<Menu> filtered = allMenus.stream()
                .filter(m -> m.getId() != null && allowedIds.contains(m.getId()))
                .collect(Collectors.toList());

        // 构建树
        List<Menu> rootMenus = filtered.stream()
                .filter(m -> m.getParentId() == null || "0".equals(m.getParentId()))
                .collect(Collectors.toList());
        for (Menu root : rootMenus) {
            fillChildren(root, filtered);
        }
        return Result.success(rootMenus);
    }

    /**
     * 将菜单及其所有父级加入集合
     */
    private void addWithParents(Menu menu, Map<Long, Menu> menuMap, Set<Long> allowedIds) {
        if (menu.getId() == null || allowedIds.contains(menu.getId())) {
            return;
        }
        allowedIds.add(menu.getId());
        if (menu.getParentId() != null && !"0".equals(menu.getParentId())) {
            try {
                Long parentId = Long.valueOf(menu.getParentId());
                Menu parent = menuMap.get(parentId);
                if (parent != null) {
                    addWithParents(parent, menuMap, allowedIds);
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
