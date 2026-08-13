package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.common.page.PageResult;
import com.citics.glxt.common.page.PageResultCommon;
import com.citics.glxt.taExport.domain.TaOtherRecord;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;

import java.util.List;

public interface TaOtherRecordService extends IService<TaOtherRecord> {

    TaOtherRecord getOne(Long id);

    List<TaOtherRecord> list(TaOtherRecordDto dto, boolean asc);

    PageResult page(TaOtherRecordDto dto);

    String display(TaOtherRecordDto dto);

    PageResultCommon displayPage(TaOtherRecordDto dto);

    void add(TaOtherRecord po);

    void addBatch(List<TaOtherRecord> poList);

    void update(TaOtherRecord po);

    void updateBatch(List<TaOtherRecord> poList);

    void updateSyncStatus(List<Long> ids, Long tbr);

    void recoverStatus(List<Long> ids, Long tbzt);

    void delete(TaOtherRecordDto dto);

}

