package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaExportGenRes;
import com.citics.glxt.taExport.model.dto.TaExportGenResDto;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;

import java.util.List;

public interface TaExportGenResService extends IService<TaExportGenRes> {

    /*TaExportGenRes getOne(Long id);*/

    List<TaExportGenRes> list(TaExportGenResDto dto);

    void add(TaExportGenRes po);

    void update(TaExportGenRes po);

    void delete(TaExportGenResDto dto);

    /*void recordAndFetchData(TaInitialOfferingRecordDto dto, Long recordId);

    void recordAndFetchData(TaParamChangeRecordDto dto, Long recordId);*/

    void recordAndFetchData(TaOtherRecordDto dto, Long recordId);

}

