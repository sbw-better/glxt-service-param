package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.citics.glxt.common.annotation.Dict;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

@Data
@TableName("TPIF_QTLXTZ")
@KeySequence(value = "SEQ_TPIF_QTLXTZ")
public class TaOtherRecord extends Model<TaOtherRecord> {

    private static final long serialVersionUID = 1L;

    @TableId("ID")
    private Long id;

    @Dict(dictCode = "MBSSCD", type = "single", convertMode = "format")
    @TableField("MBSSCD")
    private Long mbsscd;

    @Dict(objCode = "table=TPIF_MBMCPZB,display=MBMC", type = "single", convertMode = "format")
    @TableField("MBMC")
    private Long mbmc;

    @Dict(dictCode = "ZDTBFS", type = "single", convertMode = "format")
    @TableField("TBFS")
    private Long tbfs;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField("YWRQ")
    private Date ywrq;

    // 同时支持接口和excel时的接口用展示内容
    @TableField("CONTENT")
    private String content;

    // 同时支持接口和excel时的excel用展示内容
    @TableField("CONTENT2")
    private String content2;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("SCSJ")
    private Date scsj;

    @Dict(dictCode = "TBZT", type = "single", convertMode = "format")
    @TableField("TBZT")
    private Long tbzt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("TBSJ")
    private Date tbsj;

    @Dict(objCode = "table=V_TGCOMMON_SYSUSER,display=USER_NAME,key=USER_ID", type = "single", convertMode = "replace")
    @TableField("TBR")
    private Long tbr;

    @TableField("UNIQUE_KEY")
    private String uniqueKey;

    @Dict(dictCode = "QSPC", type = "single", convertMode = "format")
    @TableField("TA_CLEAR_TIME")
    private Long taClearTime;

}

