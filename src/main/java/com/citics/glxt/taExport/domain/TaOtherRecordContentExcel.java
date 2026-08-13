package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

@Data
@TableName("TPIF_QTLXTZ_EXCELDCNR")
@KeySequence(value = "SEQ_TPIF_QTLXTZ_EXCELDCNR")
public class TaOtherRecordContentExcel extends Model<TaOtherRecordContentExcel> {

    private static final long serialVersionUID = 1L;

    @TableId("ID")
    private Long id;

    @TableField("TEMP_NAME")
    private Long tempName;

    @TableField("CONTENT")
    private String content;

    @TableField("SQL")
    private String sql;

    @TableField("CREATE_TIME")
    private Date createTime;

    @TableField("EXWJMC")
    private String exwjmc;

    @TableField("EXSHEETMC")
    private String exsheetmc;

    @TableField("EXSHEETSH")
    private Long exsheetsh;

    @TableField("TPIF_QTLXTZ_ID")
    private Long tpifQtlxtzId;

}

