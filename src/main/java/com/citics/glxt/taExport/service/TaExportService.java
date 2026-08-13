package com.citics.glxt.taExport.service;

import com.citics.glxt.taExport.entity.TaCommonRequest;
import com.citics.glxt.taExport.entity.TaExportTempAllConfig;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;

import java.util.Map;

public interface TaExportService {

    /**
     * 填充ta请求体
     */
    <T> TaCommonRequest<T> constructTaRequest(String isOverWrite,
                                              T data,
                                              String function,
                                              String action,
                                              String effectiveDate,
                                              int env);

    /**
     * http发送到ta系统
     */
    String sendTaHttpReq(TaCommonRequest body, int env);

    /**
     * 获取接口格式化导出配置
     */
    Map<Long, Map<String, Map<Long, TaExportTempAllConfig>>> formatInterfaceExportConfig(Long tempType, Long paramType, Long tempId);

    /**
     * 获取EXCEL格式化导出配置
     * 确定模板后，存储顺序为：
     * EXCEL文件名称 - EXCEL sheet序号 - SQL块序号 - 具体配置
     */
    Map<String, Map<Long, Map<Long, TaExportTempAllConfig>>> formatExcelExportConfig(Long tempId, Long tempType);

    /**
     * TA新发行台账表‑生成数据
     */
    /*String fetchInitialOfferingData(TaInitialOfferingRecordDto dto);

    /**
     * TA参数变更台账‑生成数据
     *//*
    String fetchParamChangeData(TaParamChangeRecordDto dto);*/

    /**
     * TA其他类型台账表‑生成数据
     */
    String fetchOtherData(TaOtherRecordDto dto);

}
