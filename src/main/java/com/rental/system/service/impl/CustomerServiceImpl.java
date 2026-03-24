package com.rental.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.Customer;
import com.rental.system.entity.CustomerCreditLog;
import com.rental.system.entity.Order;
import com.rental.system.mapper.CustomerCreditLogMapper;
import com.rental.system.mapper.CustomerMapper;
import com.rental.system.mapper.OrderMapper;
import com.rental.system.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CustomerCreditLogMapper customerCreditLogMapper;

    @Override
    public Customer enrichCustomerMetrics(Customer customer) {
        if (customer == null || customer.getId() == null) {
            return customer;
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getCustomerId, customer.getId());
        List<Order> orders = orderMapper.selectList(wrapper);

        int completedOrders = 0;
        BigDecimal totalSpent = BigDecimal.ZERO;

        for (Order order : orders) {
            String status = order.getStatus() == null ? "" : order.getStatus().toUpperCase();
            boolean isCompleted = "COMPLETED".equals(status) || "RETURNED".equals(status);
            if (isCompleted) {
                completedOrders++;
                if (order.getTotalAmount() != null) {
                    totalSpent = totalSpent.add(order.getTotalAmount());
                }
            }
        }

        customer.setTotalRentals(completedOrders);
        customer.setTotalSpent(totalSpent);
        customer.setCreditScore(calculateCreditScore(customer.getMemberLevel(), totalSpent, customer.getBlacklisted()).finalScore);
        return customer;
    }

    @Override
    public void refreshCustomerMetrics(Long customerId) {
        refreshCustomerMetrics(customerId, "MANUAL_REFRESH");
    }

    @Override
    public void refreshCustomerMetrics(Long customerId, String reason) {
        if (customerId == null) {
            return;
        }
        Customer customer = this.getById(customerId);
        if (customer == null) {
            return;
        }

        Integer previousScore = customer.getCreditScore();
        enrichCustomerMetrics(customer);
        ScoreBreakdown scoreBreakdown = calculateCreditScore(customer.getMemberLevel(), customer.getTotalSpent(), customer.getBlacklisted());
        this.updateById(customer);

        CustomerCreditLog creditLog = new CustomerCreditLog();
        creditLog.setCustomerId(customer.getId());
        creditLog.setPreviousScore(previousScore == null ? 0 : previousScore);
        creditLog.setNewScore(customer.getCreditScore() == null ? 0 : customer.getCreditScore());
        creditLog.setBaseScore(scoreBreakdown.baseScore);
        creditLog.setSpendingScore(scoreBreakdown.spendingScore);
        creditLog.setMemberBonus(scoreBreakdown.memberBonus);
        creditLog.setBlacklisted(Boolean.TRUE.equals(customer.getBlacklisted()));
        creditLog.setReason(reason == null || reason.isEmpty() ? "MANUAL_REFRESH" : reason);
        creditLog.setCreateTime(LocalDateTime.now());
        customerCreditLogMapper.insert(creditLog);
    }

    private ScoreBreakdown calculateCreditScore(String memberLevel, BigDecimal totalSpent, Boolean blacklisted) {
        if (Boolean.TRUE.equals(blacklisted)) {
            return new ScoreBreakdown(0, 0, 0, 0);
        }
        int baseScore = 600;
        BigDecimal spent = totalSpent == null ? BigDecimal.ZERO : totalSpent;
        int spendingScore = Math.min(spent.divide(new BigDecimal("1000"), 0, RoundingMode.DOWN).intValue() * 5, 120);
        int memberBonus = getMemberBonus(memberLevel);

        int score = baseScore + spendingScore + memberBonus;
        int finalScore = score < 300 ? 300 : Math.min(score, 950);
        return new ScoreBreakdown(finalScore, baseScore, spendingScore, memberBonus);
    }

    private int getMemberBonus(String memberLevel) {
        if (memberLevel == null) return 0;
        switch (memberLevel.toUpperCase()) {
            case "SILVER":
                return 20;
            case "GOLD":
                return 40;
            case "PLATINUM":
                return 60;
            case "DIAMOND":
                return 80;
            default:
                return 0;
        }
    }

    private static class ScoreBreakdown {
        private final int finalScore;
        private final int baseScore;
        private final int spendingScore;
        private final int memberBonus;

        private ScoreBreakdown(int finalScore, int baseScore, int spendingScore, int memberBonus) {
            this.finalScore = finalScore;
            this.baseScore = baseScore;
            this.spendingScore = spendingScore;
            this.memberBonus = memberBonus;
        }
    }
}
