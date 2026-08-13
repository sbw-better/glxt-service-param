package com.citics.glxt.taExport.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.citics.glxt.taExport.domain.TaOtherRecordContentInterface;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentInterfaceDto;

import java.util.List;

public interface TaOtherRecordContentInterfaceMapper extends BaseMapper<TaOtherRecordContentInterface> {

    int addBatch(List<TaOtherRecordContentInterface> poList);

    int delete(TaOtherRecordContentInterfaceDto dto);

}

