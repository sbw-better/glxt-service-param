package com.citics.glxt.taExport.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.citics.glxt.taExport.domain.TaExportTemplateConfig;
import com.citics.glxt.taExport.model.dto.TaExportTemplateConfigDto;

import java.util.List;

public interface TaExportTemplateConfigService extends IService<TaExportTemplateConfig> {

    TaExportTemplateConfig getOne(Long id);

    List<TaExportTemplateConfig> list(TaExportTemplateConfigDto dto);

}

