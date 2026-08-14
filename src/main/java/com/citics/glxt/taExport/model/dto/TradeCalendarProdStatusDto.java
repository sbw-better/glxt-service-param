package com.citics.glxt.taExport.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * TA交易日历预设基金状态
 */
@Data
public class TradeCalendarProdStatusDto implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 销售机构ID */
    private Long broker;
}

