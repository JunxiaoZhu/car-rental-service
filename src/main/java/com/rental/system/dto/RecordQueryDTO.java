package com.rental.system.dto;

import lombok.Data;

@Data
public class RecordQueryDTO {
    /**
     * 关键词（车牌/品牌/车型）
     */
    private String keywords;

    /**
     * 开始时间（yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss）
     */
    private String startTime;

    /**
     * 结束时间（yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss）
     */
    private String endTime;

    private Integer page = 1;
    private Integer size = 10;
}

