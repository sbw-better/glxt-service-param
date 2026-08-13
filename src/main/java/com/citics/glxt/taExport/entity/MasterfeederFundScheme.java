package com.citics.glxt.taExport.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class MasterfeederFundScheme implements Serializable {

    private static final long serialVersionUID = -3237061120783944920L;

    // 有效起始日期
    private String ValidDate;

    // 主基金代码
    private String MasterCode;

    // 从基金代码
    private String FeederCode;

    // 赎回绑定是否包含业绩报酬
    private String RedemptionBinding;

    // 分红绑定是否包含业绩报酬
    private String DividendBinding;

}

