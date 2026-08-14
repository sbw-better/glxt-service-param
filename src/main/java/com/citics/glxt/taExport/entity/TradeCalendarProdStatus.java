package com.citics.glxt.taExport.entity;

import com.citics.glxt.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;

/**
 * TA交易日历预设基金状态
 *
 */
@Data
public class TradeCalendarProdStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 开放日 */
    @Excel(name = "开放日")
    private String openingDay;

    /** 基金代码 */
    @Excel(name = "基金代码")
    private String prodCode;

    /** 基金状态 */
    @Excel(name = "基金状态", readConverterExp = "0=正常开放,5=暂停申购,6=暂停赎回")
    private String prodStatus;
}

