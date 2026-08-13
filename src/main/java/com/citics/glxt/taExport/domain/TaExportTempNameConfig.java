package com.citics.glxt.taExport.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

@Data
@TableName("TPIF_MBMCPZB")
public class TaExportTempNameConfig extends Model<TaExportTempNameConfig> {

    private static final long serialVersionUID = 1L;

    @TableId("ID")
    private Long id;

    @TableField("MBMC")
    private String mbmc;

    @TableField("CSLX")
    private Long cslx;

    @TableField("TAMBJKPZXX")
    private String tambjkpzxx;

    @TableField("EXWJMC")
    private String exwjmc;

    @TableField("MBSX")
    private Long mbsx;

    @TableField("TAJKLX")
    private Long tajklx;

}

