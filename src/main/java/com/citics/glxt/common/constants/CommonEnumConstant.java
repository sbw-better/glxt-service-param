package com.citics.glxt.common.constants;

public interface CommonEnumConstant {
    /**
     * 是否
     */
// 是
    Long COMMON_YES = 1L;
    // 否
    Long COMMON_NO = 0L;

    /**
     * 环境
     */
// 生产
    int COMMON_ENV_PROD = 1;
    // 开发
    int COMMON_ENV_DEV = 2;
    // 测试
    int COMMON_ENV_TEST = 3;

    /**
     * 文件格式
     */
// XLSX
    Long FILE_XLSX = 1L;
    // TXT
    Long FILE_TXT = 2L;

    /**
     * 前端页面配置类型
     */
// 常用菜单保存
    Long WEB_CONF_MENU = 1L;
    // 查询条件保存
    Long WEB_CONF_CONDITION = 2L;

    /**
     * 查询顺序
     */
// ID正序
    int IDX_ID_ASC = 1;
    // ID逆序
    int IDX_ID_DESC = 2;
    // 排序字段正序
    int IDX_IDX_ASC = 3;
    // 排序字段逆序
    int IDX_IDX_DESC = 4;

}
