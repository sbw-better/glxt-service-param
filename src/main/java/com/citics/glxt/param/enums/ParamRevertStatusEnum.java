package com.citics.glxt.param.enums;

/**
 * 参数还原校验/还原结果状态
 */
public enum ParamRevertStatusEnum {

    /** 校验通过或还原成功 */
    CHECK_PASS(1, "校验通过/还原成功"),

    /** 校验通过但需要用户确认 */
    NEED_CONFIRM(2, "需要用户确认"),

    /** 校验失败或还原失败 */
    CHECK_FAIL(3, "校验失败/还原失败");

    private final Integer code;
    private final String desc;

    ParamRevertStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
