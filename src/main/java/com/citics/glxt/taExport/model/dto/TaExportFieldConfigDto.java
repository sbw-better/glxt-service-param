package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;

@Data
public class TaExportFieldConfigDto extends PageRequest {

    private static final long serialVersionUID = -8550511309835020648L;

    private Long id;
    private Long mbpz;
    private String taxtzdm;
    private String taxtjkzdm;
    private String qzbds;
    private Long sfgdtqta;
    private Long zdtbfs;
    private Long sfzjzd;

}

