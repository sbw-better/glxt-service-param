package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;

@Data
public class TaExportTempNameConfigDto extends PageRequest {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String mbmc;

    private Long cslx;

    private String tambjkpzxx;

    private String exwjmc;

    private Long mbsx;

}

