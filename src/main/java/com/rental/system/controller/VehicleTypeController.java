package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rental.system.common.Result;
import com.rental.system.entity.VehicleType;
import com.rental.system.service.VehicleTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle-types")
@CrossOrigin(origins = "*")
public class VehicleTypeController {

    @Autowired
    private VehicleTypeService typeService;

    @GetMapping
    public Result<List<VehicleType>> list() {
        LambdaQueryWrapper<VehicleType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleType::getSort).orderByDesc(VehicleType::getCreateTime);
        return Result.success(typeService.list(wrapper));
    }

    @PostMapping
    public Result<VehicleType> create(@RequestBody VehicleType type) {
        type.setId(null);
        type.setCreateTime(LocalDateTime.now());
        type.setUpdateTime(LocalDateTime.now());
        typeService.save(type);
        return Result.success("创建成功", type);
    }

    @PutMapping
    public Result<VehicleType> update(@RequestBody VehicleType type) {
        if (type.getId() == null) {
            return Result.error("ID不能为空");
        }
        type.setUpdateTime(LocalDateTime.now());
        typeService.updateById(type);
        return Result.success("更新成功", typeService.getById(type.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean ok = typeService.removeById(id);
        if (ok) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}

