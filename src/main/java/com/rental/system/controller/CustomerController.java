package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.PageResult;
import com.rental.system.common.Result;
import com.rental.system.entity.Customer;
import com.rental.system.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public Result<PageResult<Customer>> getCustomerList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String customerType,
            @RequestParam(required = false) String memberLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean blacklisted) {

        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();

        if (keywords != null && !keywords.isEmpty()) {
            wrapper.and(w -> w.like(Customer::getName, keywords)
                    .or().like(Customer::getPhone, keywords)
                    .or().like(Customer::getIdCard, keywords));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Customer::getStatus, status);
        }
        if (customerType != null && !customerType.isEmpty()) {
            wrapper.eq(Customer::getCustomerType, customerType);
        }
        if (memberLevel != null && !memberLevel.isEmpty()) {
            wrapper.eq(Customer::getMemberLevel, memberLevel);
        }
        if (blacklisted != null) {
            wrapper.eq(Customer::getBlacklisted, blacklisted);
        }

        wrapper.orderByDesc(Customer::getCreateTime);

        Page<Customer> pageObj = new Page<>(page, size);
        Page<Customer> result = customerService.page(pageObj, wrapper);
        result.getRecords().forEach(customerService::enrichCustomerMetrics);

        return Result.success(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        customerService.enrichCustomerMetrics(customer);
        return Result.success(customer);
    }

    @PostMapping
    public Result<Customer> saveCustomer(@RequestBody Customer customer) {
        String phone = customer.getPhone() == null ? null : customer.getPhone().trim();
        String idCard = customer.getIdCard() == null ? null : customer.getIdCard().trim();

        if (StringUtils.hasText(phone)) {
            long phoneCount = customerService.count(
                    new LambdaQueryWrapper<Customer>().eq(Customer::getPhone, phone)
            );
            if (phoneCount > 0) {
                return Result.error("手机号已存在，不允许新增");
            }
            customer.setPhone(phone);
        }

        if (StringUtils.hasText(idCard)) {
            long idCardCount = customerService.count(
                    new LambdaQueryWrapper<Customer>().eq(Customer::getIdCard, idCard)
            );
            if (idCardCount > 0) {
                return Result.error("身份证号码已存在，不允许新增");
            }
            customer.setIdCard(idCard);
        }

        customer.setId(null);
        if (customer.getMemberLevel() == null || customer.getMemberLevel().isEmpty()) {
            customer.setMemberLevel("NORMAL");
        }
        customer.setCreateTime(LocalDateTime.now());
        customer.setUpdateTime(LocalDateTime.now());
        customerService.save(customer);
        customerService.refreshCustomerMetrics(customer.getId(), "CUSTOMER_CREATED");
        return Result.success("客户添加成功", customerService.getById(customer.getId()));
    }

    @PutMapping
    public Result<Customer> updateCustomer(@RequestBody Customer customer) {
        if (customer.getId() == null) {
            return Result.error("客户ID不能为空");
        }
        if (customer.getMemberLevel() == null || customer.getMemberLevel().isEmpty()) {
            customer.setMemberLevel("NORMAL");
        }
        customer.setUpdateTime(LocalDateTime.now());
        customerService.updateById(customer);
        customerService.refreshCustomerMetrics(customer.getId(), "CUSTOMER_UPDATED");
        return Result.success("客户更新成功", customerService.getById(customer.getId()));
    }

    @PutMapping("/{id}")
    public Result<Customer> updateCustomerByPath(@PathVariable Long id, @RequestBody Customer customer) {
        customer.setId(id);
        return updateCustomer(customer);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCustomer(@PathVariable Long id) {
        boolean success = customerService.removeById(id);
        if (success) {
            return Result.success("客户删除成功", true);
        }
        return Result.error("客户删除失败");
    }

    /**
     * 加入黑名单
     */
    @PostMapping("/{id}/blacklist")
    public Result<Boolean> addToBlacklist(@PathVariable Long id, @RequestBody(required = false) String reason) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        customer.setBlacklisted(true);
        customer.setUpdateTime(LocalDateTime.now());
        customerService.updateById(customer);
        customerService.refreshCustomerMetrics(customer.getId(), "ADD_TO_BLACKLIST");
        return Result.success("已加入黑名单", true);
    }

    /**
     * 移出黑名单
     */
    @DeleteMapping("/{id}/blacklist")
    public Result<Boolean> removeFromBlacklist(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        customer.setBlacklisted(false);
        customer.setUpdateTime(LocalDateTime.now());
        customerService.updateById(customer);
        customerService.refreshCustomerMetrics(customer.getId(), "REMOVE_FROM_BLACKLIST");
        return Result.success("已移出黑名单", true);
    }

    @GetMapping("/stats")
    public Result<List<Customer>> getCustomerStats(
            @RequestParam(required = false) Boolean blacklisted) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        if (blacklisted != null) {
            wrapper.eq(Customer::getBlacklisted, blacklisted);
        }
        List<Customer> list = customerService.list(wrapper);
        return Result.success(list);
    }
}
