package com.citics.glxt.common.constants;

/**
 * 参数留痕常量
 */
public interface DeptConstant {

    /**
     * 机构类型
     */
    // 销售商
    Long DEPT_TYPE_BROKER = 1L;

    /**
     * 关联机构状态
     */
    // 正常
    Long PROD_DEPT_STATUS_NORMAL = 1L;
    // 删除
    Long PROD_DEPT_STATUS_DELETE = 2L;
    // 失效
    Long PROD_DEPT_STATUS_EXPIRE = 3L;

    /**
     * 机构ID
     */
    // 上海陆享158
    Long DEPT_158_SHLX = 757L;
    // 永安期货525
    Long DEPT_525_YAQH = 370L;
    // 甬兴证券675
    Long DEPT_675_YXZQ = 969L;

}

