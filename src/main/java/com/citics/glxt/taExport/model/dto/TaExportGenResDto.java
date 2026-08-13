package com.citics.glxt.taExport.model.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.List;

@Data
public class TaExportGenResDto extends Model<TaExportGenResDto> {

    private static final long serialVersionUID = 1L;

    private Long id;
    private List<Long> ids;
    private Long tempId;
    private Long type;
    private Long createBy;

}
