package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

@Data
@TableName("TPIF_QTLXTZ_JKDCNR")
@KeySequence(value = "SEQ_TPIF_QTLXTZ_JKDCNR")
public class TaOtherRecordContentInterface extends Model<TaOtherRecordContentInterface> {

    private static final long serialVersionUID = 1L;

    @TableId("ID")
    private Long id;

    @TableField("TEMP_NAME")
    private Long tempName;

    @TableField("TA_NAME")
    private String taName;

    @TableField("TA_SUB_NAME")
    private String taSubName;

    @TableField("TA_SUB_NO")
    private Long taSubNo;

    @TableField("CONTENT")
    private String content;

    @TableField("SQL")
    private String sql;

    @TableField("CREATE_TIME")
    private Date createTime;

    @TableField("TPIF_QTLXTZ_ID")
    private Long tpifQtlxtzId;

}

