package com.citics.glxt.taExport.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class TaCommonRequest<T> implements Serializable {

    private static final long serialVersionUID = 6539852083754316720L;

    private String isOverWrite;
    private String taCode;
    private T data;
    private String function;
    private String sign;
    private String action;
    private String effectiveDate;
    private String username;

}

