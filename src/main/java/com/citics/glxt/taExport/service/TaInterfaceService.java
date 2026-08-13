package com.citics.glxt.taExport.service;

import com.alibaba.fastjson.JSONArray;
import com.citics.glxt.taExport.entity.TaClearStatusInfo;

import java.util.List;

public interface TaInterfaceService {

    /**
     * TA6产品清算状态查询
     */
    List<TaClearStatusInfo> queryTa6ClearStatus(List<String> prodCodeList, String transDate);

    /**
     * TA6产品信息查询
     */
    JSONArray queryTa6ProdInfo(List<String> prodCodeList);

    /**
     * TA6检测不存在的产品
     */
    List<String> checkTa6NotExistProd(List<String> prodCodeList);

    /**
     * TA6检测存在的机构
     */
    List<String> checkTa6ExistDept(List<String> depCodeList, String depType);

    /**
     * TA6机构信息查询
     */
    JSONArray queryTa6DeptInfo(List<String> depCodeList, String depType);

    /**
     * TA6检测不存在的机构
     */
    List<String> checkTa6NotExistDept(List<String> depCodeList, String depType);

}

