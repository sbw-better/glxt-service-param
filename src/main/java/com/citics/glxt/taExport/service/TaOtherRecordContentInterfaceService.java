package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaOtherRecordContentInterface;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentInterfaceDto;

import java.util.List;

public interface TaOtherRecordContentInterfaceService extends IService<TaOtherRecordContentInterface> {

    TaOtherRecordContentInterface getOne(Long id);

    List<TaOtherRecordContentInterface> list(TaOtherRecordContentInterfaceDto dto);

    void add(TaOtherRecordContentInterface po);

    void addBatch(List<TaOtherRecordContentInterface> poList);

    void addBatchMapper(List<TaOtherRecordContentInterface> poList);

    void update(TaOtherRecordContentInterface po);

    void delete(TaOtherRecordContentInterfaceDto dto);

    void deleteMapper(TaOtherRecordContentInterfaceDto dto);

}

