package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

@Data
@TableName("TPIF_MBZDPZB")
public class TaExportFieldConfig extends Model<TaExportFieldConfig> {

    private static final long serialVersionUID = -5413931489401128251L;

    @TableId("ID")
    private Long id;

    @TableField("MBPZ")
    private Long mbpz;

    @TableField("TAXTZDM")
    private String taxtzdm;

    @TableField("TAXTJKZDM")
    private String taxtjkzdm;

    @TableField("QZBDS")
    private String qzbds;

    @TableField("SFGDTGTA")
    private Long sfgdtgta;

    @TableField("EXCELZDMC")
    private String excelzdmc;

    @TableField("EXCELZDSX")
    private Long excelzdsx;

    @TableField("ZDTBFS")
    private Long zdtbfs;

    @TableField("SFZJZD")
    private Long sfzjzd;

}

