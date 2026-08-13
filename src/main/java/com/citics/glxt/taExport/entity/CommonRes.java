package com.citics.glxt.taExport.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class CommonRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private String data;
    private String msg;
    private int code;

}

