package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaExportTempNameConfig;
import com.citics.glxt.taExport.model.dto.TaExportTempNameConfigDto;

import java.util.List;

public interface TaExportTempNameConfigService extends IService<TaExportTempNameConfig> {

    TaExportTempNameConfig getOne(Long id);

    List<TaExportTempNameConfig> list(TaExportTempNameConfigDto dto);

}

