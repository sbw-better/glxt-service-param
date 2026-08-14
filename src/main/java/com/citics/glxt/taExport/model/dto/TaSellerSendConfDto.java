package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;

@Data
public class TaSellerSendConfDto extends PageRequest {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String sellerCode;
    private String sellerName;
    private String fileFormat;
    private String sztPath;

    private Long fileFormatSingle;
    private Long fileFormatFlag;
}

