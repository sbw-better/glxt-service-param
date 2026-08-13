package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.citics.glxt.common.annotation.Dict;
import lombok.Data;

@Data
@TableName("TPIF_MBPZB")
public class TaExportTemplateConfig extends Model<TaExportTemplateConfig> {

    private static final long serialVersionUID = 1L;

    @TableId("ID")
    private Long id;

    @TableField("MBLX")
    private Long mblx;

    @TableField("ZMBMC")
    private String zmbmc;

    @TableField("MBSSCD")
    private Long mbsscd;

    @Dict(objCode = "table=TPIF_MBMCPZB,display=MBMC", type = "single", convertMode = "format")
    @TableField("MBMC")
    private Long mbmc;

    @TableField("MBSQLYJ")
    private String mbsqlyj;

    @TableField("QYTJ")
    private String qytj;

    @TableField("SQLKXH")
    private Long sqlkxh;

    @TableField("TAZMBJKMC")
    private String tazmbjkmc;

    @TableField("EXSHEETMC")
    private String exsheetmc;

    @TableField("EXSHEETSH")
    private Long exsheetsh;

}

