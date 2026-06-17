package com.citics.glxt.param.model.vo;

import com.citics.glxt.common.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 参数变更记录VO
 */
@Data
public class ParamChangeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 参数变更记录ID */
    private Long id;

    /** 参数类别 */
    @Dict(dictCode = "CSLB", type = "single", convertMode = "format")
    private Long paramType;

    /** 产品名称 */
    @Dict(objCode = "table=TPIF_CPDM,display=CPQC", type = "single", convertMode = "replace")
    private Long prodId;

    /** 产品代码 */
    private String prodCode;

    /** 客户名称 */
    @Dict(objCode = "table=TJG_CYR,display=QC", type = "single", convertMode = "replace")
    private Long managerId;

    /** 机构名称 */
    @Dict(objCode = "table=TPIF_JGXX,display=MC", type = "single", convertMode = "replace")
    private Long institutionId;

    /** 业务类别 */
    private String serviceType;

    /** 业务类别字典值 */
    private String serviceTypeKey;

    /** 关键参数 */
    private String keyParam;

    /** 参数名称 */
    private String paramName;

    /** 表ID */
    private Long tableId;

    /** 表名 */
    private String tableName;

    /** 字段名称 */
    private String columnName;

    /** 修改前 */
    private String beforeVal;

    /** 修改后 */
    private String afterVal;

    /** 修改前字典值 */
    private String beforeValDic;

    /** 修改后字典值 */
    private String afterValDic;

    /** 子表修改前 */
    private String subBeforeVal;

    /** 子表修改后 */
    private String subAfterVal;

    /** 业务来源 */
    @Dict(objCode = "table=TPIF_GGLYPZB,display=YWLYMC", type = "single", convertMode = "format")
    private Long serviceSource;

    /** 业务来源类型 */
    @Dict(dictCode = "LYBLX", type = "single", convertMode = "format")
    private Long serviceSourceType;

    /** 业务来源名称 */
    private String serviceSourceName;

    /** 参数修改人 */
    @Dict(objCode = "table=TUSER,display=NAME", type = "single", convertMode = "replace")
    private Long paramUpdateBy;

    /** 参数修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date paramUpdateTime;

    /** 绑定流程 */
    @Dict(objCode = "table=TPIF_LCGJZDLH,display=LCBT,key=INSTIO", type = "single", convertMode = "replace")
    private Long instId;

    /** 流程链接ID */
    @Dict(objCode = "table=TPIF_LCGJZDLH,display=LCBT,key=INSTIO", type = "multi", convertMode = "replace")
    private String relInstId;

    /** 流程链接 */
    private String wflink;

    /** 流程类型 */
    @Dict(objCode = "table=ENTITY_LCLX,display=NAME", type = "single", convertMode = "replace")
    private Long wfType;

    /** 绑定文档 */
    @Dict(objCode = "table=TPIF_CPDWK,display=WDMC", type = "multi", convertMode = "replace")
    private String docIds;

    /** 绑定邮件 */
    @Dict(objCode = "table=T_P_MAIL_RECORD,display=TITLE", type = "multi", convertMode = "replace")
    private String mailIds;

    /** 流程TA执行日 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date taStartDate;

    /** 生效日 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveDate;

    /** 操作状态 */
    @Dict(dictCode = "CZZT", type = "single", convertMode = "format")
    private Long operationStatus;

    /** 备注 */
    private String remark;

    /** 合并ID（新） */
    private Long mergeId;

    /** 合并ID（原） */
    @Dict(type = "multi", convertMode = "format")
    private String mergeIdsOrigin;

    /** 是否对外展示 */
    @Dict(dictCode = "SF", type = "single", convertMode = "format")
    private Long externalDisplay;

    /** 留痕logId */
    private Long logId;

    /** 记录创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 记录修改人 */
    @Dict(objCode = "table=V_T6COMMON_SYSUSER,display=USER_NAME,key=USER_ID", type = "single", convertMode = "replace")
    private Long updateBy;

    /** 记录修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 颜色区分 */
    private Integer color;

}