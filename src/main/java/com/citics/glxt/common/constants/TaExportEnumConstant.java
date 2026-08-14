package com.citics.glxt.common.constants;

public interface TaExportEnumConstant {
    Integer TA_ASYNC_NO = 1;

    /**
     * TA操作
     */
    Long TA_OP_GEN = 1L;

    /**
     * 参数变更台账-生成状态
     */
// 多次修改
    Long TA_EXPORT_PARAM_GEN_PROCESSING = 1L;
    // 流程退回
    Long TA_EXPORT_PARAM_GEN_SUCCESS = 2L;
    // 在途交易
    Long TA_EXPORT_PARAM_GEN_ERROR = 3L;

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
     * 台账-同步状态
     */
// 未同步
    Long TA_EXPORT_SYNC_STATUS_NO = 1L;
    // 已同步
    Long TA_EXPORT_SYNC_STATUS_YES = 2L;
    // 无需同步
    Long TA_EXPORT_SYNC_STATUS_NOT_REQUIRED = 3L;
    // 重新生成
    Long TA_EXPORT_SYNC_STATUS_REFETCH = 4L;
    // 已同步但有变化
    Long TA_EXPORT_SYNC_STATUS_YES_CHANGE = 5L;
    // 历史未同步记录
    Long TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD = 6L;
    // 历史已同步记录
    Long TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD = 7L;

    /**
     * TA字段同步方式
     */
// 接口
    Long TA_FILED_SYNC_TYPE_INTERFACE = 1L;
    // EXCEL
    Long TA_FILED_SYNC_TYPE_EXCEL = 2L;
    // 接口和EXCEL
    Long TA_FILED_SYNC_TYPE_INTERFACE_EXCEL = 3L;

    /**
     * 台账-模板类型
     */
// 新增
    Long TA_EXPORT_TEMP_TYPE_ADD = 1L;
    // 修改（留痕表）
    Long TA_EXPORT_TEMP_TYPE_UPDATE_PARAM_CHANGE = 2L;
    // 修改（有效期表）
    Long TA_EXPORT_TEMP_TYPE_UPDATE_VALID_DATE = 3L;
    // 其他
    Long TA_EXPORT_TEMP_TYPE_OTHER = 4L;

    /**
     * 是否固定提供TA
     */
    // 不提供
    Long TA_PROVIDE_NO = 0L;
    // 提供
    Long TA_PROVIDE_YES = 1L;
    // 仅展示
    Long TA_PROVIDE_DISPLAY_ONLY = 2L;

    /**
     * 是否
     */
// 是
    Long COMMON_YES = 1L;
    // 否
    Long COMMON_NO = 0L;

    /**
     * TA质控-机构类型
     */
// 管理人
    String TA_QUALITY_CONTROL_DEPT_MANAGER = "1";
    // 销售商
    String TA_QUALITY_CONTROL_DEPT_BROKER = "2";
    // 托管行
    String TA_QUALITY_CONTROL_DEPT_CUSTODY_BANK = "3";

    /**
     * TA异步生成
     */
// 同步
    Long TA_SELLER_FILE_FORMAT_TXT = 1L;
    // 异步
    Long TA_SELLER_FILE_FORMAT_XLSX = 2L;

    /**
     * TA参数类型
     */
// 1|数值
    Long TA_FIELD_TYPE_DECIMAL = 1L;
    // 2|单选
    Long TA_FIELD_TYPE_DIC = 2L;
    // 3|多选
    Long TA_FIELD_TYPE_MULTI_DIC = 3L;
    // 4|日期
    Long TA_FIELD_TYPE_DATE = 4L;
    // 5|日期+时间
    Long TA_FIELD_TYPE_DATETIME = 5L;
    // 6|字符
    Long TA_FIELD_TYPE_VARCHAR = 6L;


}
