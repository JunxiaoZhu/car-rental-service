package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rental.system.common.Result;
import com.rental.system.entity.VehicleColor;
import com.rental.system.service.VehicleColorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle-colors")
@CrossOrigin(origins = "*")
public class VehicleColorController {

    @Autowired
    private VehicleColorService colorService;

    @GetMapping
    public Result<List<VehicleColor>> list() {
        LambdaQueryWrapper<VehicleColor> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleColor::getSort).orderByDesc(VehicleColor::getCreateTime);
        return Result.success(colorService.list(wrapper));
    }

    @PostMapping
    public Result<VehicleColor> create(@RequestBody VehicleColor color) {
        color.setId(null);
        color.setCreateTime(LocalDateTime.now());
        color.setUpdateTime(LocalDateTime.now());
        colorService.save(color);
        return Result.success("创建成功", color);
    }

    @PutMapping
    public Result<VehicleColor> update(@RequestBody VehicleColor color) {
        if (color.getId() == null) {
            return Result.error("ID不能为空");
        }
        color.setUpdateTime(LocalDateTime.now());
        colorService.updateById(color);
        return Result.success("更新成功", colorService.getById(color.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean ok = colorService.removeById(id);
        if (ok) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}

