package com.rental.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.system.entity.Order;

import java.util.List;

public interface OrderService extends IService<Order> {
    List<Order> findConflictedOrders(Long vehicleId, String startTime, String endTime);

    /**
     * 将已超出预约还车时间且仍未完成的订单标记为逾期
     */
    void markOverdueOrders();
}
