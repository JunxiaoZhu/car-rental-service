package com.rental.system.controller;

import com.rental.system.common.Result;
import com.rental.system.entity.ParkingLocation;
import com.rental.system.service.ParkingLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/parking-locations")
@CrossOrigin(origins = "*")
public class ParkingLocationController {

    @Autowired
    private ParkingLocationService parkingLocationService;

    @GetMapping
    public Result<List<ParkingLocation>> list() {
        List<ParkingLocation> list = parkingLocationService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<ParkingLocation> getById(@PathVariable Long id) {
        ParkingLocation one = parkingLocationService.getById(id);
        if (one == null) {
            return Result.error("停放点不存在");
        }
        return Result.success(one);
    }

    @PostMapping
    public Result<ParkingLocation> create(@RequestBody ParkingLocation body) {
        body.setId(null);
        body.setCreateTime(LocalDateTime.now());
        body.setUpdateTime(LocalDateTime.now());
        if (body.getCurrentVehicles() == null) {
            body.setCurrentVehicles(0);
        }
        parkingLocationService.save(body);
        return Result.success("添加成功", body);
    }

    @PutMapping
    public Result<ParkingLocation> update(@RequestBody ParkingLocation body) {
        if (body.getId() == null) {
            return Result.error("ID不能为空");
        }
        body.setUpdateTime(LocalDateTime.now());
        parkingLocationService.updateById(body);
        return Result.success("修改成功", parkingLocationService.getById(body.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean ok = parkingLocationService.removeById(id);
        if (ok) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }
}
