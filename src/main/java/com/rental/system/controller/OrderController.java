package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.entity.Customer;
import com.rental.system.entity.Order;
import com.rental.system.entity.Vehicle;
import com.rental.system.mapper.CustomerMapper;
import com.rental.system.mapper.VehicleMapper;
import com.rental.system.service.FinanceRecordService;
import com.rental.system.service.OrderService;
import com.rental.system.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private FinanceRecordService financeRecordService;

    @GetMapping
    public Result<PageResult<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long customerId) {

        // 查询前自动刷新逾期状态
        orderService.markOverdueOrders();

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keywords)) {
            String kw = keywords.trim();

            List<Long> customerIds = new ArrayList<>();
            List<Customer> customerList = customerMapper.selectList(
                    new LambdaQueryWrapper<Customer>()
                            .select(Customer::getId)
                            .and(w -> w.like(Customer::getName, kw).or().like(Customer::getPhone, kw))
            );
            for (Customer c : customerList) {
                if (c.getId() != null) customerIds.add(c.getId());
            }

            List<Long> vehicleIds = new ArrayList<>();
            List<Vehicle> vehicleList = vehicleMapper.selectList(
                    new LambdaQueryWrapper<Vehicle>()
                            .select(Vehicle::getId)
                            .and(w -> w.like(Vehicle::getPlateNumber, kw)
                                    .or().like(Vehicle::getBrand, kw)
                                    .or().like(Vehicle::getModel, kw))
            );
            for (Vehicle v : vehicleList) {
                if (v.getId() != null) vehicleIds.add(v.getId());
            }

            wrapper.and(w -> {
                w.like(Order::getOrderNo, kw);
                if (!customerIds.isEmpty()) {
                    w.or().in(Order::getCustomerId, customerIds);
                }
                if (!vehicleIds.isEmpty()) {
                    w.or().in(Order::getVehicleId, vehicleIds);
                }
            });
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }
        if (vehicleId != null) {
            wrapper.eq(Order::getVehicleId, vehicleId);
        }
        if (customerId != null) {
            wrapper.eq(Order::getCustomerId, customerId);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> pageObj = new Page<>(page, size);
        Page<Order> result = orderService.page(pageObj, wrapper);

        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @PostMapping
    public Result<Order> saveOrder(@RequestBody Order order) {
        // 默认生成订单号与初始状态
        if (order.getOrderNo() == null || order.getOrderNo().trim().isEmpty()) {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            order.setOrderNo("ORD" + ts + rand);
        }
        if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
            order.setStatus("PENDING");
        }
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderService.save(order);

        // 创建订单后，锁定车辆为已预订，避免重复下单
        if (order.getVehicleId() != null) {
            vehicleService.updateVehicleStatus(order.getVehicleId(), "RESERVED");
        }
        return Result.success("订单创建成功", order);
    }

    @PutMapping
    public Result<Order> updateOrder(@RequestBody Order order) {
        if (order.getId() == null) {
            return Result.error("订单ID不能为空");
        }
        order.setUpdateTime(LocalDateTime.now());
        orderService.updateById(order);
        return Result.success("订单更新成功", orderService.getById(order.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteOrder(@PathVariable Long id) {
        boolean success = orderService.removeById(id);
        if (success) {
            return Result.success("订单删除成功", true);
        }
        return Result.error("订单删除失败");
    }

    @GetMapping("/vehicle/{vehicleId}/conflicts")
    public Result<List<Order>> checkVehicleConflicts(
            @PathVariable Long vehicleId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        List<Order> conflicts = orderService.findConflictedOrders(vehicleId, startTime, endTime);
        return Result.success(conflicts);
    }

    /**
     * 更新订单状态（取车/还车/取消）
     */
    @PutMapping("/{id}/status")
    public Result<Boolean> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        String status = body == null ? null : body.get("status");
        if (status == null || status.trim().isEmpty()) {
            return Result.error("状态不能为空");
        }
        String target = status.trim().toUpperCase();
        String previousStatus = order.getStatus() == null ? "" : order.getStatus().trim().toUpperCase();
        order.setStatus(target);
        order.setUpdateTime(LocalDateTime.now());
        orderService.updateById(order);

        // 订单完成时记录租赁收入（避免重复入账）
        if ("COMPLETED".equals(target) && !"COMPLETED".equals(previousStatus)) {
            financeRecordService.recordIncome(
                    "ORDER_RENTAL",
                    order.getId(),
                    order.getId(),
                    order.getVehicleId(),
                    order.getCustomerId(),
                    "租赁",
                    order.getTotalAmount(),
                    LocalDateTime.now(),
                    "系统",
                    String.format("订单%s完成入账", order.getOrderNo())
            );
        }

        // 同步车辆状态（简化状态机）
        if (order.getVehicleId() != null) {
            if ("ACTIVE".equals(target) || "PICKED_UP".equals(target) || "IN_USE".equals(target)) {
                vehicleService.updateVehicleStatus(order.getVehicleId(), "RENTED");
            } else if ("RETURNED".equals(target) || "CANCELLED".equals(target) || "COMPLETED".equals(target)) {
                vehicleService.updateVehicleStatus(order.getVehicleId(), "AVAILABLE");
            } else if ("PENDING".equals(target)) {
                vehicleService.updateVehicleStatus(order.getVehicleId(), "RESERVED");
            }
        }

        return Result.success("状态更新成功", true);
    }
}
