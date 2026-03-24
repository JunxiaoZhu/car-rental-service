package com.rental.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.system.common.Result;
import com.rental.system.entity.FinanceRecord;
import com.rental.system.service.FinanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@CrossOrigin(origins = "*")
public class FinanceRecordController {

    @Autowired
    private FinanceRecordService financeRecordService;

    @GetMapping("/records")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer direction,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keywords,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime
    ) {
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(FinanceRecord::getBizType, "YEAR_CLOSE");
        if (direction != null) wrapper.eq(FinanceRecord::getDirection, direction);
        if (StringUtils.hasText(category)) wrapper.eq(FinanceRecord::getCategory, category.trim());
        if (StringUtils.hasText(keywords)) {
            String kw = keywords.trim();
            wrapper.and(w -> w.like(FinanceRecord::getRemark, kw)
                    .or().like(FinanceRecord::getCategory, kw)
                    .or().like(FinanceRecord::getBizType, kw));
        }
        if (StringUtils.hasText(startTime)) wrapper.ge(FinanceRecord::getOccurTime, startTime.trim());
        if (StringUtils.hasText(endTime)) wrapper.le(FinanceRecord::getOccurTime, endTime.trim());
        wrapper.orderByDesc(FinanceRecord::getOccurTime);

        Page<FinanceRecord> p = new Page<>(page, pageSize);
        Page<FinanceRecord> result = financeRecordService.page(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @GetMapping("/year-close-records")
    public Result<Map<String, Object>> yearCloseRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer year
    ) {
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinanceRecord::getBizType, "YEAR_CLOSE");
        if (year != null) {
            wrapper.ge(FinanceRecord::getOccurTime, LocalDateTime.of(year, Month.JANUARY, 1, 0, 0))
                    .lt(FinanceRecord::getOccurTime, LocalDateTime.of(year + 1, Month.JANUARY, 1, 0, 0));
        }
        wrapper.orderByDesc(FinanceRecord::getOccurTime);
        Page<FinanceRecord> p = new Page<>(page, pageSize);
        Page<FinanceRecord> result = financeRecordService.page(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @GetMapping("/annual-summary")
    public Result<Map<String, Object>> annualSummary(@RequestParam(required = false) Integer year) {
        return Result.success(financeRecordService.buildAnnualSummary(year));
    }

    @PostMapping("/year-close")
    public Result<Map<String, Object>> yearClose(@RequestBody(required = false) Map<String, Object> body) {
        Integer year = null;
        String operator = "系统";
        if (body != null) {
            Object yearObj = body.get("year");
            if (yearObj instanceof Number) {
                year = ((Number) yearObj).intValue();
            } else if (yearObj instanceof String && StringUtils.hasText((String) yearObj)) {
                year = Integer.parseInt(((String) yearObj).trim());
            }
            Object operatorObj = body.get("operator");
            if (operatorObj instanceof String && StringUtils.hasText((String) operatorObj)) {
                operator = ((String) operatorObj).trim();
            }
        }
        Map<String, Object> summary = financeRecordService.buildAnnualSummary(year);
        int y = (Integer) summary.get("year");
        BigDecimal profit = (BigDecimal) summary.get("profit");

        // 同一年允许重做年结：先删除旧年结记录
        String yearlyType = "YEAR_CLOSE";
        LambdaQueryWrapper<FinanceRecord> yearlyWrapper = new LambdaQueryWrapper<FinanceRecord>()
                .eq(FinanceRecord::getBizType, yearlyType)
                .ge(FinanceRecord::getOccurTime, LocalDateTime.of(y, Month.JANUARY, 1, 0, 0))
                .lt(FinanceRecord::getOccurTime, LocalDateTime.of(y + 1, Month.JANUARY, 1, 0, 0));
        financeRecordService.remove(yearlyWrapper);

        int direction = profit.compareTo(BigDecimal.ZERO) >= 0 ? 1 : 2;
        BigDecimal amount = profit.abs();
        String remark = String.format("%d年年结：收入%s，支出%s，净利润%s",
                y, summary.get("income"), summary.get("expense"), profit);

        FinanceRecord record = (direction == 1)
                ? financeRecordService.recordIncome(yearlyType, null, null, null, null, "年结", amount, LocalDateTime.now(), operator, remark)
                : financeRecordService.recordExpense(yearlyType, null, null, null, null, "年结", amount, LocalDateTime.now(), operator, remark);

        Map<String, Object> data = new HashMap<>();
        data.put("summary", summary);
        data.put("yearCloseRecord", record);
        return Result.success("年结完成", data);
    }
}
