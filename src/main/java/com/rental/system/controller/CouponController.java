package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rental.system.common.Result;
import com.rental.system.entity.Coupon;
import com.rental.system.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@CrossOrigin(origins = "*")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping
    public Result<List<Coupon>> list(@RequestParam(required = false) String status) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            wrapper.eq(Coupon::getStatus, status);
        }
        wrapper.orderByDesc(Coupon::getCreateTime);
        List<Coupon> list = couponService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Coupon> getById(@PathVariable Long id) {
        Coupon coupon = couponService.getById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        return Result.success(coupon);
    }

    @PostMapping
    public Result<Coupon> create(@RequestBody Coupon coupon) {
        // 校验编码唯一
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getCode, coupon.getCode());
        if (couponService.count(wrapper) > 0) {
            return Result.error("优惠券码已存在");
        }
        coupon.setId(null);
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        if (coupon.getStatus() == null || coupon.getStatus().isEmpty()) {
            coupon.setStatus("ACTIVE");
        }
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        couponService.save(coupon);
        return Result.success("优惠券创建成功", coupon);
    }

    @PutMapping
    public Result<Coupon> update(@RequestBody Coupon coupon) {
        if (coupon.getId() == null) {
            return Result.error("优惠券ID不能为空");
        }
        Coupon exist = couponService.getById(coupon.getId());
        if (exist == null) {
            return Result.error("优惠券不存在");
        }
        // 编码不允许修改，如前端传值则忽略
        coupon.setCode(exist.getCode());
        coupon.setUpdateTime(LocalDateTime.now());
        couponService.updateById(coupon);
        return Result.success("优惠券更新成功", couponService.getById(coupon.getId()));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean ok = couponService.removeById(id);
        if (ok) {
            return Result.success("优惠券删除成功", true);
        }
        return Result.error("优惠券删除失败");
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Coupon coupon = couponService.getById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        coupon.setStatus(status);
        coupon.setUpdateTime(LocalDateTime.now());
        couponService.updateById(coupon);
        return Result.success("状态更新成功", true);
    }
}

