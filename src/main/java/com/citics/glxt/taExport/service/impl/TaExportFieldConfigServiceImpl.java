package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.citics.glxt.taExport.domain.TaExportFieldConfig;
import com.citics.glxt.taExport.mapper.TaExportFieldConfigMapper;
import com.citics.glxt.taExport.model.dto.TaExportFieldConfigDto;
import com.citics.glxt.taExport.service.TaExportFieldConfigService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TaExportFieldConfigServiceImpl extends ServiceImpl<TaExportFieldConfigMapper, TaExportFieldConfig> implements TaExportFieldConfigService {

    @Override
    public TaExportFieldConfig getOne(Long id) {
        LambdaQueryWrapper<TaExportFieldConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaExportFieldConfig::getId, id);
        return this.getOne(wrapper);
    }

    @Override
    public List<TaExportFieldConfig> list(TaExportFieldConfigDto dto) {
        LambdaQueryWrapper<TaExportFieldConfig> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(dto)) {
            if (ObjectUtil.isNotNull(dto.getId())) {
                wrapper.eq(TaExportFieldConfig::getId, dto.getId());
            }
            if (ObjectUtil.isNotNull(dto.getMbpz())) {
                wrapper.eq(TaExportFieldConfig::getMbpz, dto.getMbpz());
            }
            if (ObjectUtil.isNotNull(dto.getZdtbfs())) {
                wrapper.apply("INSTR(','||ZDTBFS||',', ','+"+dto.getZdtbfs()+",')>0");
            }
            if (ObjectUtil.isNotNull(dto.getSfzjzd())) {
                wrapper.eq(TaExportFieldConfig::getSfzjzd, dto.getSfzjzd());
            }
        }
        wrapper.orderByAsc(TaExportFieldConfig::getExcelzdsx);
        wrapper.orderByAsc(TaExportFieldConfig::getTaxtjkzdm);
        return this.list(wrapper);
    }

}

