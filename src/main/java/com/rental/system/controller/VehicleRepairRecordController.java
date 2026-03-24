package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.dto.RecordQueryDTO;
import com.rental.system.dto.VehicleRepairRecordVO;
import com.rental.system.entity.Vehicle;
import com.rental.system.entity.VehicleRepair;
import com.rental.system.mapper.VehicleMapper;
import com.rental.system.mapper.VehicleRepairMapper;
import com.rental.system.util.DateTimeParseUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vehicle-repair-records")
@CrossOrigin(origins = "*")
public class VehicleRepairRecordController {

    @Autowired
    private VehicleRepairMapper vehicleRepairMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @GetMapping
    public Result<PageResult<VehicleRepairRecordVO>> list(RecordQueryDTO query) {
        LambdaQueryWrapper<VehicleRepair> wrapper = new LambdaQueryWrapper<>();

        LocalDateTime start = DateTimeParseUtil.parseStart(query.getStartTime());
        LocalDateTime end = DateTimeParseUtil.parseEnd(query.getEndTime());
        if (start != null) wrapper.ge(VehicleRepair::getRepairEndTime, start);
        if (end != null) wrapper.le(VehicleRepair::getRepairEndTime, end);

        // 关键词过滤（通过车辆表反查 vehicleIds）
        if (StringUtils.hasText(query.getKeywords())) {
            String kw = query.getKeywords().trim();
            List<Vehicle> matched = vehicleMapper.selectList(
                    new LambdaQueryWrapper<Vehicle>()
                            .like(Vehicle::getPlateNumber, kw)
                            .or().like(Vehicle::getBrand, kw)
                            .or().like(Vehicle::getModel, kw)
            );
            if (matched.isEmpty()) {
                return Result.success(new PageResult<>(0L, Collections.emptyList()));
            }
            List<Long> vehicleIds = matched.stream().map(Vehicle::getId).collect(Collectors.toList());
            wrapper.in(VehicleRepair::getVehicleId, vehicleIds);
        }

        wrapper.orderByDesc(VehicleRepair::getRepairEndTime);

        Page<VehicleRepair> pageObj = new Page<>(query.getPage(), query.getSize());
        Page<VehicleRepair> result = vehicleRepairMapper.selectPage(pageObj, wrapper);

        List<VehicleRepair> records = result.getRecords();
        Map<Long, Vehicle> vehicleMap = loadVehicleMap(records.stream().map(VehicleRepair::getVehicleId).collect(Collectors.toSet()));

        List<VehicleRepairRecordVO> vos = records.stream().map(r -> {
            VehicleRepairRecordVO vo = new VehicleRepairRecordVO();
            BeanUtils.copyProperties(r, vo);
            Vehicle v = vehicleMap.get(r.getVehicleId());
            if (v != null) {
                vo.setPlateNumber(v.getPlateNumber());
                vo.setBrand(v.getBrand());
                vo.setModel(v.getModel());
            }
            return vo;
        }).collect(Collectors.toList());

        return Result.success(new PageResult<>(result.getTotal(), vos));
    }

    private Map<Long, Vehicle> loadVehicleMap(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyMap();
        List<Vehicle> vehicles = vehicleMapper.selectBatchIds(ids);
        Map<Long, Vehicle> map = new HashMap<>();
        for (Vehicle v : vehicles) {
            map.put(v.getId(), v);
        }
        return map;
    }
}

