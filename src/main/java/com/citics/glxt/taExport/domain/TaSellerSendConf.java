package com.citics.glxt.taExport.domain;

import lombok.Data;

import java.io.Serializable;

@Data
public class TaSellerSendConf implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String sellerCode;
    private String sellerName;
    private String fileFormat;
    private String sztPath;
    private Long okSwitch;
}

