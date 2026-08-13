package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.citics.glxt.taExport.domain.TaOtherRecordContentExcel;
import com.citics.glxt.taExport.mapper.TaOtherRecordContentExcelMapper;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentExcelDto;
import com.citics.glxt.taExport.service.TaOtherRecordContentExcelService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TaOtherRecordContentExcelServiceImpl extends ServiceImpl<TaOtherRecordContentExcelMapper, TaOtherRecordContentExcel> implements TaOtherRecordContentExcelService {

    @Resource
    private TaOtherRecordContentExcelMapper taOtherRecordContentExcelMapper;

    @Override
    public TaOtherRecordContentExcel getOne(Long id) {
        LambdaQueryWrapper<TaOtherRecordContentExcel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaOtherRecordContentExcel::getId, id);
        return this.getOne(wrapper);
    }

    @Override
    public List<TaOtherRecordContentExcel> list(TaOtherRecordContentExcelDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentExcel> wrapper = getWrapper(dto);
        wrapper.orderByAsc(TaOtherRecordContentExcel::getExsheetsh);
        wrapper.orderByAsc(TaOtherRecordContentExcel::getId);
        return this.list(wrapper);
    }

    @Override
    public void add(TaOtherRecordContentExcel po) {
        this.save(po);
    }

    @Override
    public void addBatch(List<TaOtherRecordContentExcel> poList) {
        this.saveBatch(poList);
    }

    @Override
    public void addBatchMapper(List<TaOtherRecordContentExcel> poList) {
        taOtherRecordContentExcelMapper.addBatch(poList);
    }

    @Override
    public void update(TaOtherRecordContentExcel po) {
        this.updateById(po);
    }

    @Override
    public void delete(TaOtherRecordContentExcelDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentExcel> wrapper = getWrapper(dto);
        this.remove(wrapper);
    }

    @Override
    public void deleteMapper(TaOtherRecordContentExcelDto dto) {
        taOtherRecordContentExcelMapper.delete(dto);
    }

    private LambdaQueryWrapper<TaOtherRecordContentExcel> getWrapper(TaOtherRecordContentExcelDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentExcel> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(dto)) {
            if (ObjectUtil.isNotEmpty(dto.getId())) {
                wrapper.eq(TaOtherRecordContentExcel::getId, dto.getId());
            }
            if (ObjectUtil.isNotEmpty(dto.getIds())) {
                wrapper.in(TaOtherRecordContentExcel::getId, dto.getIds());
            }
            if (ObjectUtil.isNotEmpty(dto.getTempName())) {
                wrapper.eq(TaOtherRecordContentExcel::getTempName, dto.getTempName());
            }
            if (ObjectUtil.isNotEmpty(dto.getTpifQtlxtzId())) {
                wrapper.eq(TaOtherRecordContentExcel::getTpifQtlxtzId, dto.getTpifQtlxtzId());
            }
            if (ObjectUtil.isNotEmpty(dto.getTpifQtlxtzIds())) {
                wrapper.in(TaOtherRecordContentExcel::getTpifQtlxtzId, dto.getTpifQtlxtzIds());
            }
        }
        return wrapper;
    }

}

