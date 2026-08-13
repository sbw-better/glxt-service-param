package com.citics.glxt.taExport.service;

import com.citics.glxt.taExport.entity.CommonRes;
import com.citics.glxt.taExport.entity.MasterfeederFundScheme;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;

import java.util.List;

public interface TaExportEntryService {

    /**
     * TA新发行台账表-生成数据
     *//*
    String fetchTaInitialOfferingData(TaInitialOfferingRecordDto dto);

    *//**
     * TA新发行台账表-同步TA系统
     *//*
    String exportTaInitialOfferingData(TaInitialOfferingRecordDto dto);

    *//**
     * TA新发行台账表-变更状态
     *//*
    String recoverStatus(TaInitialOfferingRecordDto dto);

    *//**
     * TA参数变更台账-生成数据
     *//*
    String generateParamChangeData(TaParamChangeRecordDto dto);

    *//**
     * TA参数变更台账-查询生成结果
     *//*
    TaExportGenRes getGenerateResult(Long createBy);

    *//**
     * TA参数变更台账表-同步TA系统
     *//*
    String exportTaParamChangeData(TaParamChangeRecordDto dto);

    *//**
     * TA参数变更台账表-变更状态
     *//*
    String recoverStatus(TaParamChangeRecordDto dto);*/

    /**
     * TA其他台账-生成数据
     * 调用异步接口
     */
    String generateTaOtherRecordData(TaOtherRecordDto dto);

    /**
     * TA其他类型台账表-导出EXCEL
     */
    CommonRes exportTaOtherDataExcel(TaOtherRecordDto dto);

    /**
     * TA其他类型台账表-同步TA系统
     */
    String exportTaOtherDataInterface(TaOtherRecordDto dto);

    /**
     * TA其他类型台账-变更状态
     */
    String recoverStatus(TaOtherRecordDto dto);

    /**
     * TA特殊台账-添加数据检验
     *//*
    CommonRes generateTaExportSpecDataCheck(TaSpecRecordDto dto);

    *//**
     * TA特殊台账-添加数据
     *//*
    String generateTaExportSpecData(TaSpecRecordDto dto);

    *//**
     * TA特殊参数导出-查询字段
     *//*
    PageResult selectTaExportSpecColumnPage(TaExportSpecParamConfigDto dto);

    *//**
     * TA特殊参数导出-新增字段
     *//*
    String addTaExportSpecColumn(TaExportSpecParamConfig po);

    *//**
     * TA特殊参数导出-修改字段
     *//*
    String modifyTaExportSpecColumn(TaExportSpecParamConfig po);

    *//**
     * TA特殊参数导出-删除字段
     *//*
    String dropTaExportSpecColumn(TaExportSpecParamConfigDto dto);

    *//**
     * TA代销交易日历预设基金状态Q7文件传送深证通
     *//*
    String tradeCalendarProdStatusSwitch(Long broker);

    *//**
     * TA代销交易日历预设基金状态Q7文件传送深证通
     *//*
    void taQ7FileGenerateAndSend();*/

    /**
     * TA其他类型台账-生成台账前的check方法
     */
    List<MasterfeederFundScheme> fetchCheck(TaOtherRecordDto dto) throws Exception;

}

