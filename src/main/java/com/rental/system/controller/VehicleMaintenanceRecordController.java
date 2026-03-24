package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.dto.RecordQueryDTO;
import com.rental.system.dto.VehicleMaintenanceRecordVO;
import com.rental.system.entity.Vehicle;
import com.rental.system.entity.VehicleMaintenanceRecord;
import com.rental.system.mapper.VehicleMaintenanceRecordMapper;
import com.rental.system.mapper.VehicleMapper;
import com.rental.system.util.DateTimeParseUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vehicle-maintenance-records")
@CrossOrigin(origins = "*")
public class VehicleMaintenanceRecordController {

    @Autowired
    private VehicleMaintenanceRecordMapper vehicleMaintenanceRecordMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @GetMapping
    public Result<PageResult<VehicleMaintenanceRecordVO>> list(RecordQueryDTO query) {
        LambdaQueryWrapper<VehicleMaintenanceRecord> wrapper = new LambdaQueryWrapper<>();

        LocalDateTime start = DateTimeParseUtil.parseStart(query.getStartTime());
        LocalDateTime end = DateTimeParseUtil.parseEnd(query.getEndTime());
        if (start != null) wrapper.ge(VehicleMaintenanceRecord::getServiceDate, start);
        if (end != null) wrapper.le(VehicleMaintenanceRecord::getServiceDate, end);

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
            wrapper.in(VehicleMaintenanceRecord::getVehicleId, vehicleIds);
        }

        wrapper.orderByDesc(VehicleMaintenanceRecord::getServiceDate);

        Page<VehicleMaintenanceRecord> pageObj = new Page<>(query.getPage(), query.getSize());
        Page<VehicleMaintenanceRecord> result = vehicleMaintenanceRecordMapper.selectPage(pageObj, wrapper);

        List<VehicleMaintenanceRecord> records = result.getRecords();
        Map<Long, Vehicle> vehicleMap = loadVehicleMap(records.stream().map(VehicleMaintenanceRecord::getVehicleId).collect(Collectors.toSet()));

        List<VehicleMaintenanceRecordVO> vos = records.stream().map(r -> {
            VehicleMaintenanceRecordVO vo = new VehicleMaintenanceRecordVO();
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

