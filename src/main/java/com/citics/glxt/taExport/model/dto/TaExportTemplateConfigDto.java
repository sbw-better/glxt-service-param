package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;

import java.util.List;

@Data
public class TaExportTemplateConfigDto extends PageRequest {

    private static final long serialVersionUID = -4275899388737456783L;

    private Long id;

    private Long mblx;

    private String zmbmc;

    private Long mbsscd;

    private Long mbmc;

    private List<Long> mbmcs;

    private String mbsqlyj;

    private String qytj;

    private Long sqlkxh;

    private String tazmbjkmc;

    private String exsheetmc;

    private Long exsheetsh;

}

