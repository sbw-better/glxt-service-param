package com.citics.glxt.param.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 参数变更记录实体
 */
@Data
public class ParamChange implements Serializable {

    private static final long serialVersionUID = -1067909561022138503L;

    /** 参数变更记录ID */
    private Long id;

    /** 参数类别 */
    private Long paramType;

    /** 产品ID */
    private Long prodId;

    /** 产品代码 */
    private String prodCode;

    /** 客户ID */
    private Long managerId;

    /** 机构ID */
    private Long institutionId;

    /** 业务类别 */
    private String serviceType;

    /** 业务类别Key值 */
    private String serviceTypeKey;

    /** 关键参数 */
    private String keyParam;

    /** 参数名称 */
    private String paramName;

    /** 表名 */
    private String tableName;

    /** 表ID */
    private Long tableId;

    /** 记录源ID */
    private Long recordOriginId;

    /** 字段名称 */
    private String columnName;

    /** 修改前字典值 */
    private String beforeValDic;

    /** 修改后字典值 */
    private String afterValDic;

    /** 子表修改前 */
    private String subBeforeVal;

    /** 子表修改后 */
    private String subAfterVal;

    /** 修改前 */
    private String beforeVal;

    /** 修改后 */
    private String afterVal;

    /** 业务来源 */
    private Long serviceSource;

    /** 业务来源类型 */
    private Long serviceSourceType;

    /** 业务来源名称 */
    private String serviceSourceName;

    /** 参数修改人 */
    private Long paramUpdateBy;

    /** 参数修改时间 */
    private Date paramUpdateTime;

    /** 绑定流程 */
    private Long instId;

    /** 流程类型 */
    private Long wfType;

    /** 修改流程 */
    private String relInstId;

    /** 绑定文档 */
    private String docIds;

    /** 绑定邮件 */
    private String mailIds;

    /** 流程TA执行日 */
    private Date taStartDate;

    /** 生效日 */
    private Date effectiveDate;

    /** 操作状态 */
    private Long operationStatus;

    /** 备注 */
    private String remark;

    /** 合并ID（新） */
    private Long mergeId;

    /** 合并ID（原） */
    private String mergeIdsOrigin;

    /** 是否对外展示 */
    private Long externalDisplay;

    /** 留痕logId */
    private Long logId;

    /** 记录创建时间 */
    private Date createTime;

    /** 记录修改人 */
    private Long updateBy;

    /** 记录修改时间 */
    private Date updateTime;

    /** TA台账生成标识 */
    private Long taRecordFetchFlag;

}