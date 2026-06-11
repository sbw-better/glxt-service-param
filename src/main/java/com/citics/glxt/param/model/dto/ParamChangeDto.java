package com.citics.glxt.param.model.dto;

import com.citics.glxt.common.page.PageRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 参数变更查询DTO
 */
@Data
public class ParamChangeDto extends PageRequest implements Serializable {

    private static final long serialVersionUID = -3240119159548552416L;

    /** 操作 */
    private Long op;

    /** 参数变更记录ID */
    private Long id;

    /** 参数变更记录IDs */
    private List<Long> ids;

    /** 参数类别 */
    private Long paramType;

    /** 参数类别列表 */
    private List<Long> paramTypeList;

    /** 产品ID */
    private Long prodId;

    /** 产品ID列表 */
    private List<Long> prodIds;

    /** 产品代码 */
    private String prodCode;

    /** 产品名称 */
    private String prodName;

    /** 客户ID */
    private Long managerId;

    /** 客户名称 */
    private String managerName;

    /** 机构ID */
    private Long institutionId;

    /** 机构名称 */
    private String institutionName;

    /** 业务类别 */
    private String serviceType;

    /** 关键参数 */
    private String keyParam;

    /** 参数名称 */
    private String paramName;

    /** 表名 */
    private String tableName;

    /** 表ID */
    private Long tableId;

    /** 字段名称 */
    private String columnName;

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

    /** 参数修改人列表 */
    private List<Long> paramUpdateByList;

    /** 参数修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date paramUpdateTime;

    /** 绑定流程 */
    private Long instId;

    /** 关联流程 */
    private List<Long> relInstIdList;

    /** 关联流程 */
    private String relInstId;

    /** 流程类型 */
    private Long wfType;

    /** 绑定文档查询 */
    private Long docId;

    /** 绑定文档查询 */
    private String docIdStr;

    /** 绑定文档 */
    private List<Long> docIds;

    /** 绑定邮件查询 */
    private Long mailId;

    /** 绑定邮件查询 */
    private String mailIdStr;

    /** 绑定邮件 */
    private List<Long> mailIds;

    /** 是否绑定 */
    private Long bind;

    /** TA台账生成标识 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date taStartDate;

    /** 生效日 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date effectiveDate;

    /** 操作状态 */
    private Long operationStatus;

    /** 操作状态列表 */
    private List<Long> operationStatusList;

    /** 操作状态列表（非） */
    private List<Long> operationStatusListNot;

    /** 备注 */
    private String remark;

    /** 合并ID（新） */
    private Long mergeId;

    /** 合并ID（原）单个查询 */
    private Long mergeIdOrigin;

    /** 合并IDs（原） */
    private String mergeIdsOrigin;

    /** 是否对外展示 */
    private Long externalDisplay;

    /** 留痕logId */
    private Long logId;

    /** 查询时间类型 */
    private Long timeType;

    /** 查询开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startTime;

    /** 查询结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endTime;

    /** 记录创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 记录修改人 */
    private Long updateBy;

    /** 记录修改时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 是否运营参数管理 */
    private Integer opParam;

    /** TA台账生成标识 */
    private Long taRecordFetchFlag;

    /** 有效期表处理状态 */
    private Long validTableExecStatus;

    /** 原生生效日 */
    private Date originEffectiveDate;

    // 子表拓展字段（服务层用到）
    private String subBeforeVal;
    private String afterValDic;
    private String beforeValDic;
    private Long recordOriginId;
}