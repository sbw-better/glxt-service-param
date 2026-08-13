package com.citics.glxt.taExport.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class TaClearStatusInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String prodCode;
    private String clearStatus;
    private String groupKind;
    private Integer transDate;

}
