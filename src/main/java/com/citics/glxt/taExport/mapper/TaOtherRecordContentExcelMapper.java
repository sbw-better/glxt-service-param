package com.citics.glxt.taExport.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.citics.glxt.taExport.domain.TaOtherRecordContentExcel;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentExcelDto;

import java.util.List;

public interface TaOtherRecordContentExcelMapper extends BaseMapper<TaOtherRecordContentExcel> {

    int addBatch(List<TaOtherRecordContentExcel> poList);

    int delete(TaOtherRecordContentExcelDto dto);

}

