package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.citics.glxt.taExport.domain.TaOtherRecordContentInterface;
import com.citics.glxt.taExport.mapper.TaOtherRecordContentInterfaceMapper;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentInterfaceDto;
import com.citics.glxt.taExport.service.TaOtherRecordContentInterfaceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TaOtherRecordContentInterfaceServiceImpl extends ServiceImpl<TaOtherRecordContentInterfaceMapper, TaOtherRecordContentInterface> implements TaOtherRecordContentInterfaceService {

    @Resource
    private TaOtherRecordContentInterfaceMapper taOtherRecordContentInterfaceMapper;

    @Override
    public TaOtherRecordContentInterface getOne(Long id) {
        LambdaQueryWrapper<TaOtherRecordContentInterface> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaOtherRecordContentInterface::getId, id);
        return this.getOne(wrapper);
    }

    @Override
    public List<TaOtherRecordContentInterface> list(TaOtherRecordContentInterfaceDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentInterface> wrapper = getWrapper(dto);
        wrapper.orderByDesc(TaOtherRecordContentInterface::getId);
        return this.list(wrapper);
    }

    @Override
    public void add(TaOtherRecordContentInterface po) {
        this.save(po);
    }

    @Override
    public void addBatch(List<TaOtherRecordContentInterface> poList) {
        this.saveBatch(poList);
    }

    @Override
    public void addBatchMapper(List<TaOtherRecordContentInterface> poList) {
        taOtherRecordContentInterfaceMapper.addBatch(poList);
    }

    @Override
    public void update(TaOtherRecordContentInterface po) {
        this.updateById(po);
    }

    @Override
    public void delete(TaOtherRecordContentInterfaceDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentInterface> wrapper = getWrapper(dto);
        this.remove(wrapper);
    }

    @Override
    public void deleteMapper(TaOtherRecordContentInterfaceDto dto) {
        taOtherRecordContentInterfaceMapper.delete(dto);
    }

    private LambdaQueryWrapper<TaOtherRecordContentInterface> getWrapper(TaOtherRecordContentInterfaceDto dto) {
        LambdaQueryWrapper<TaOtherRecordContentInterface> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(dto)) {
            if (ObjectUtil.isNotEmpty(dto.getId())) {
                wrapper.eq(TaOtherRecordContentInterface::getId, dto.getId());
            }
            if (ObjectUtil.isNotEmpty(dto.getIds())) {
                wrapper.in(TaOtherRecordContentInterface::getId, dto.getIds());
            }
            if (ObjectUtil.isNotEmpty(dto.getTempName())) {
                wrapper.eq(TaOtherRecordContentInterface::getTempName, dto.getTempName());
            }
            if (ObjectUtil.isNotEmpty(dto.getTpifQtlxtzId())) {
                wrapper.eq(TaOtherRecordContentInterface::getTpifQtlxtzId, dto.getTpifQtlxtzId());
            }
            if (ObjectUtil.isNotEmpty(dto.getTpifQtlxtzIds())) {
                wrapper.in(TaOtherRecordContentInterface::getTpifQtlxtzId, dto.getTpifQtlxtzIds());
            }
        }
        return wrapper;
    }
}

