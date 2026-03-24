package com.rental.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.system.entity.FinanceRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public interface FinanceRecordService extends IService<FinanceRecord> {
    FinanceRecord recordIncome(String bizType, Long bizId, Long orderId, Long vehicleId, Long customerId,
                               String category, BigDecimal amount, LocalDateTime occurTime, String operator, String remark);

    FinanceRecord recordExpense(String bizType, Long bizId, Long orderId, Long vehicleId, Long customerId,
                                String category, BigDecimal amount, LocalDateTime occurTime, String operator, String remark);

    Map<String, Object> buildAnnualSummary(Integer year);
}
