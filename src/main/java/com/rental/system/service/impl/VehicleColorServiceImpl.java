package com.rental.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.VehicleColor;
import com.rental.system.mapper.VehicleColorMapper;
import com.rental.system.service.VehicleColorService;
import org.springframework.stereotype.Service;

@Service
public class VehicleColorServiceImpl extends ServiceImpl<VehicleColorMapper, VehicleColor> implements VehicleColorService {
}

