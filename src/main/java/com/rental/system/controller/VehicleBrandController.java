package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rental.system.common.Result;
import com.rental.system.entity.VehicleBrand;
import com.rental.system.service.VehicleBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle-brands")
@CrossOrigin(origins = "*")
public class VehicleBrandController {

    @Autowired
    private VehicleBrandService brandService;

    @GetMapping
    public Result<List<VehicleBrand>> list() {
        LambdaQueryWrapper<VehicleBrand> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(VehicleBrand::getSort).orderByDesc(VehicleBrand::getCreateTime);
        return Result.success(brandService.list(wrapper));
    }

    @PostMapping
    public Result<VehicleBrand> create(@RequestBody VehicleBrand brand) {
        brand.setId(null);
        brand.setCreateTime(LocalDateTime.now());
        brand.setUpdateTime(LocalDateTime.now());
        brandService.save(brand);
        return Result.success("创建成功", brand);
    }

    @PutMapping
    public Result<VehicleBrand> update(@RequestBody VehicleBrand brand) {
        if (brand.getId() == null) {
            return Result.error("ID不能为空");
        }
        brand.setUpdateTime(LocalDateTime.now());
        brandService.updateById(brand);
        return Result.success("更新成功", brandService.getById(brand.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean ok = brandService.removeById(id);
        if (ok) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}

