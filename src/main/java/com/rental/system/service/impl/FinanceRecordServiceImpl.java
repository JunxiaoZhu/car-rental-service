package com.rental.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.system.entity.FinanceRecord;
import com.rental.system.mapper.FinanceRecordMapper;
import com.rental.system.service.FinanceRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FinanceRecordServiceImpl extends ServiceImpl<FinanceRecordMapper, FinanceRecord> implements FinanceRecordService {

    @Override
    public FinanceRecord recordIncome(String bizType, Long bizId, Long orderId, Long vehicleId, Long customerId,
                                      String category, BigDecimal amount, LocalDateTime occurTime, String operator, String remark) {
        return createRecord(1, bizType, bizId, orderId, vehicleId, customerId, category, amount, occurTime, operator, remark);
    }

    @Override
    public FinanceRecord recordExpense(String bizType, Long bizId, Long orderId, Long vehicleId, Long customerId,
                                       String category, BigDecimal amount, LocalDateTime occurTime, String operator, String remark) {
        return createRecord(2, bizType, bizId, orderId, vehicleId, customerId, category, amount, occurTime, operator, remark);
    }

    private FinanceRecord createRecord(Integer direction, String bizType, Long bizId, Long orderId, Long vehicleId, Long customerId,
                                       String category, BigDecimal amount, LocalDateTime occurTime, String operator, String remark) {
        FinanceRecord record = new FinanceRecord();
        record.setDirection(direction);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setOrderId(orderId);
        record.setVehicleId(vehicleId);
        record.setCustomerId(customerId);
        record.setCategory(category);
        record.setAmount(amount == null ? BigDecimal.ZERO : amount);
        record.setOccurTime(occurTime == null ? LocalDateTime.now() : occurTime);
        record.setOperator(operator == null ? "系统" : operator);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        this.save(record);
        return record;
    }

    @Override
    public Map<String, Object> buildAnnualSummary(Integer year) {
        int y = year == null ? LocalDateTime.now().getYear() : year;
        LocalDateTime start = LocalDateTime.of(y, Month.JANUARY, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(y + 1, Month.JANUARY, 1, 0, 0, 0);

        List<FinanceRecord> list = this.list(new LambdaQueryWrapper<FinanceRecord>()
                .ge(FinanceRecord::getOccurTime, start)
                .lt(FinanceRecord::getOccurTime, end)
                .ne(FinanceRecord::getBizType, "YEAR_CLOSE"));

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (FinanceRecord record : list) {
            if (record.getDirection() != null && record.getDirection() == 1) {
                income = income.add(record.getAmount() == null ? BigDecimal.ZERO : record.getAmount());
            } else if (record.getDirection() != null && record.getDirection() == 2) {
                expense = expense.add(record.getAmount() == null ? BigDecimal.ZERO : record.getAmount());
            }
        }

        Map<String, Object> map = new HashMap<>();
        map.put("year", y);
        map.put("income", income);
        map.put("expense", expense);
        map.put("profit", income.subtract(expense));
        map.put("count", list.size());
        return map;
    }
}
