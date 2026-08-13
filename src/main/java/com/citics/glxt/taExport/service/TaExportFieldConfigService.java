package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaExportFieldConfig;
import com.citics.glxt.taExport.model.dto.TaExportFieldConfigDto;

import java.util.List;

public interface TaExportFieldConfigService extends IService<TaExportFieldConfig> {

    TaExportFieldConfig getOne(Long id);

    List<TaExportFieldConfig> list(TaExportFieldConfigDto dto);

}

