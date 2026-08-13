package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaOtherRecordContentExcel;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentExcelDto;

import java.util.List;

public interface TaOtherRecordContentExcelService extends IService<TaOtherRecordContentExcel> {

    TaOtherRecordContentExcel getOne(Long id);

    List<TaOtherRecordContentExcel> list(TaOtherRecordContentExcelDto dto);

    void add(TaOtherRecordContentExcel po);

    void addBatch(List<TaOtherRecordContentExcel> poList);

    void addBatchMapper(List<TaOtherRecordContentExcel> poList);

    void update(TaOtherRecordContentExcel po);

    void delete(TaOtherRecordContentExcelDto dto);

    void deleteMapper(TaOtherRecordContentExcelDto dto);

}

