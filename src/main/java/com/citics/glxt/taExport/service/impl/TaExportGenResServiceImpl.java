package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.citics.glxt.common.utils.redis.RedisUtils;
import com.citics.glxt.taExport.domain.TaExportGenRes;
import com.citics.glxt.taExport.mapper.TaExportGenResMapper;
import com.citics.glxt.taExport.model.dto.TaExportGenResDto;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;
import com.citics.glxt.taExport.service.TaExportGenResService;
import com.citics.glxt.taExport.service.TaExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_PARAM_GEN_ERROR;
import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_PARAM_GEN_SUCCESS;

@Slf4j
@Service
public class TaExportGenResServiceImpl extends ServiceImpl<TaExportGenResMapper, TaExportGenRes> implements TaExportGenResService {

    @Resource
    private TaExportService taExportService;

    @Resource
    private RedisUtils redisUtils;

    /*@Override
    public TaExportGenRes getOne(Long id) {
        LambdaQueryWrapper<TaExportGenRes> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaExportGenRes::getId, id);
        return this.getOne(wrapper);
    }*/

    @Override
    public List<TaExportGenRes> list(TaExportGenResDto dto) {
        LambdaQueryWrapper<TaExportGenRes> wrapper = getWrapper(dto);
        wrapper.orderByDesc(TaExportGenRes::getId);
        return this.list(wrapper);
    }

    @Override
    public void add(TaExportGenRes po) {
        this.save(po);
    }

    @Override
    public void update(TaExportGenRes po) {
        this.updateById(po);
    }

    @Override
    public void delete(TaExportGenResDto dto) {
        LambdaQueryWrapper<TaExportGenRes> wrapper = getWrapper(dto);
        this.remove(wrapper);
    }

    private LambdaQueryWrapper<TaExportGenRes> getWrapper(TaExportGenResDto dto) {
        LambdaQueryWrapper<TaExportGenRes> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(dto)) {
            if (ObjectUtil.isNotEmpty(dto.getId())) {
                wrapper.eq(TaExportGenRes::getId, dto.getId());
            }
            if (ObjectUtil.isNotEmpty(dto.getIds())) {
                wrapper.in(TaExportGenRes::getId, dto.getIds());
            }
            if (ObjectUtil.isNotEmpty(dto.getTempId())) {
                wrapper.eq(TaExportGenRes::getTempId, dto.getTempId());
            }
            if (ObjectUtil.isNotEmpty(dto.getType())) {
                wrapper.eq(TaExportGenRes::getType, dto.getType());
            }
            if (ObjectUtil.isNotEmpty(dto.getCreateBy())) {
                wrapper.eq(TaExportGenRes::getCreateBy, dto.getCreateBy());
            }
        }
        return wrapper;
    }

    /*@Override
    @Async("taskExecutor")
    public void recordAndFetchData(TaInitialOfferingRecordDto dto, Long recordId) {
        String errMsg = null;
        try {
            // 生成数据（内部保持一个事务）
            errMsg = taExportService.fetchInitialOfferingData(dto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("TA新发行台账生成失败，err={}", e.getMessage());
            errMsg = errMsg == null ? e.getMessage() : errMsg + e.getMessage();
        } finally {
            // 更新执行结果为成功或失败
            TaExportGenRes res = new TaExportGenRes();
            res.setId(recordId);
            res.setMsg(errMsg);
            res.setEndTime(new Date());
            if (StringUtils.isEmpty(errMsg)) {
                res.setStatus(TA_EXPORT_PARAM_GEN_SUCCESS);
            } else {
                res.setStatus(TA_EXPORT_PARAM_GEN_ERROR);
            }
            update(res);

            // 释放锁
            redisUtils.delete("param:ta‑initial‑gen:wait");
            log.info("TA新发行台账‑生成数据，执行结束! recordId={}", recordId);
        }
    }

    @Override
    @Async("taskExecutor")
    public void recordAndFetchData(TaParamChangeRecordDto dto, Long recordId) {
        String errMsg = null;
        try {
            // 生成数据（内部保持一个事务）
            errMsg = taExportService.fetchParamChangeData(dto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("TA参数变更台账生成失败，err={}", e.getMessage());
            errMsg = errMsg == null ? e.getMessage() : errMsg + e.getMessage();
        } finally {
            // 更新执行结果
            TaExportGenRes res = new TaExportGenRes();
            res.setId(recordId);
            res.setMsg(errMsg);
            res.setEndTime(new Date());
            if (StringUtils.isEmpty(errMsg)) {
                res.setStatus(TA_EXPORT_PARAM_GEN_SUCCESS);
            } else {
                res.setStatus(TA_EXPORT_PARAM_GEN_ERROR);
            }
            update(res);

            // 释放锁
            redisUtils.delete("param:ta‑param‑change‑gen:wait");
            log.info("TA参数变更台账‑生成数据，执行结束! recordId={}", recordId);
        }
    }*/

    @Override
    @Async("taskExecutor")
    public void recordAndFetchData(TaOtherRecordDto dto, Long recordId) {
        // 性能观测：该日志时间点是线程池实际取到任务的时刻，可与生成记录 startTime 对比排队耗时。
        long taskStart = System.currentTimeMillis();
        log.info("TA其他台账耗时-异步任务开始执行, recordId={}, tempId={}, bizDate={}",
                recordId, dto.getMbmc(), dto.getYwrq());
        String errMsg = null;
        try {
            // 生成数据（内部保持一个事务）
            errMsg = taExportService.fetchOtherData(dto);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("TA其他台账生成失败，err={}", e.getMessage());
            errMsg = errMsg == null ? e.getMessage() : errMsg + e.getMessage();
        } finally {
            // 更新执行结果
            TaExportGenRes res = new TaExportGenRes();
            res.setId(recordId);
            res.setMsg(errMsg);
            res.setEndTime(new Date());
            if (StringUtils.isEmpty(errMsg)) {
                res.setStatus(TA_EXPORT_PARAM_GEN_SUCCESS);
            } else {
                res.setStatus(TA_EXPORT_PARAM_GEN_ERROR);
            }
            try {
                update(res);
            } finally {
                // 健壮性优化：状态写入失败时仍释放锁，避免同模板后续请求只能等待 TTL 到期。
                String redisKey = "param:ta-other-gen-" + dto.getMbmc() + ":wait";
                redisUtils.delete(redisKey);
            }
            log.info("TA其他台账耗时-异步任务执行结束, recordId={}, tempId={}, costMs={}, errMsg={}",
                    recordId, dto.getMbmc(), System.currentTimeMillis() - taskStart, errMsg);
        }
    }
}

