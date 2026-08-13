package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.citics.glxt.common.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("T_TA_EXPORT_GEN_RES")
@KeySequence(value = "SEQ_TA_EXPORT_GEN_RES")
public class TaExportGenRes extends Model<TaExportGenRes> {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private Long id;

    @Dict(objCode = "table=TPIF_MBMCPZB,display=MBMC", type = "single", convertMode = "format")
    @TableField("TEMP_ID")
    private Long tempId;

    @TableField("TYPE")
    private Long type;

    @TableField("PARAM")
    private String param;

    @Dict(dictCode = "TACSSCZT", type = "single", convertMode = "format")
    @TableField("STATUS")
    private Long status;

    @TableField("MSG")
    private String msg;

    @Dict(objCode = "table=V_TGCOMMON_SYSUSER,display=USER_NAME,key=USER_ID", type = "single", convertMode = "replace")
    @TableField("CREATE_BY")
    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("START_TIME")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("END_TIME")
    private Date endTime;

}

