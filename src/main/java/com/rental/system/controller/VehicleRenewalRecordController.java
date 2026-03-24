package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.dto.RecordQueryDTO;
import com.rental.system.dto.VehicleRenewalRecordVO;
import com.rental.system.entity.Vehicle;
import com.rental.system.entity.VehicleInsuranceRenewal;
import com.rental.system.mapper.VehicleInsuranceRenewalMapper;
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
@RequestMapping("/api/vehicle-renewal-records")
@CrossOrigin(origins = "*")
public class VehicleRenewalRecordController {

    @Autowired
    private VehicleInsuranceRenewalMapper vehicleInsuranceRenewalMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @GetMapping
    public Result<PageResult<VehicleRenewalRecordVO>> list(RecordQueryDTO query) {
        LambdaQueryWrapper<VehicleInsuranceRenewal> wrapper = new LambdaQueryWrapper<>();

        LocalDateTime start = DateTimeParseUtil.parseStart(query.getStartTime());
        LocalDateTime end = DateTimeParseUtil.parseEnd(query.getEndTime());
        if (start != null) wrapper.ge(VehicleInsuranceRenewal::getRenewalDate, start);
        if (end != null) wrapper.le(VehicleInsuranceRenewal::getRenewalDate, end);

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
            wrapper.in(VehicleInsuranceRenewal::getVehicleId, vehicleIds);
        }

        wrapper.orderByDesc(VehicleInsuranceRenewal::getRenewalDate);

        Page<VehicleInsuranceRenewal> pageObj = new Page<>(query.getPage(), query.getSize());
        Page<VehicleInsuranceRenewal> result = vehicleInsuranceRenewalMapper.selectPage(pageObj, wrapper);

        List<VehicleInsuranceRenewal> records = result.getRecords();
        Map<Long, Vehicle> vehicleMap = loadVehicleMap(records.stream().map(VehicleInsuranceRenewal::getVehicleId).collect(Collectors.toSet()));

        List<VehicleRenewalRecordVO> vos = records.stream().map(r -> {
            VehicleRenewalRecordVO vo = new VehicleRenewalRecordVO();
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

