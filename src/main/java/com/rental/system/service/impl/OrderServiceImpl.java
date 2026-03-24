package com.rental.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.Order;
import com.rental.system.mapper.OrderMapper;
import com.rental.system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public List<Order> findConflictedOrders(Long vehicleId, String startTime, String endTime) {
        return orderMapper.findConflictingOrders(vehicleId, startTime, endTime);
    }

    @Override
    public void markOverdueOrders() {
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper
                .in(Order::getStatus, Arrays.asList("ACTIVE", "PICKED_UP", "IN_USE"))
                .lt(Order::getReserveEndTime, now)
                .set(Order::getStatus, "OVERDUE")
                .set(Order::getUpdateTime, now);
        this.update(updateWrapper);
    }
}
