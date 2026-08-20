package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.citics.glxt.common.factory.PageFactory;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.page.PageResult;
import com.citics.glxt.common.page.PageResultCommon;
import com.citics.glxt.common.service.CommonService;
import com.citics.glxt.common.utils.date.DateUtils;
import com.citics.glxt.common.utils.page.PageUtils;
import com.citics.glxt.common.utils.service.ServiceUtil;
import com.citics.glxt.taExport.domain.TaOtherRecord;
import com.citics.glxt.taExport.mapper.TaOtherRecordMapper;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentExcelDto;
import com.citics.glxt.taExport.model.dto.TaOtherRecordContentInterfaceDto;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;
import com.citics.glxt.taExport.service.TaOtherRecordContentExcelService;
import com.citics.glxt.taExport.service.TaOtherRecordContentInterfaceService;
import com.citics.glxt.taExport.service.TaOtherRecordService;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_SYNC_STATUS_YES;

@Service
@Slf4j
public class TaOtherRecordServiceImpl extends ServiceImpl<TaOtherRecordMapper, TaOtherRecord> implements TaOtherRecordService {

    @Resource
    private TaOtherRecordContentExcelService taOtherRecordContentExcelService;

    @Resource
    private TaOtherRecordContentInterfaceService taOtherRecordContentInterfaceService;

    @Resource
    private CommonService commonService;


    @Override
    public TaOtherRecord getOne(Long id) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaOtherRecord::getId, id);
        return this.getOne(wrapper);
    }

    @Override
    public List<TaOtherRecord> list(TaOtherRecordDto dto, boolean asc) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = getWrapper(dto);
        if (asc) {
            wrapper.orderByAsc(TaOtherRecord::getId);
        } else {
            wrapper.orderByDesc(TaOtherRecord::getId);
        }
        return this.list(wrapper);
    }

    @Override
    public String display(TaOtherRecordDto dto) {
        long totalStart = System.currentTimeMillis();
        List<String> checkResultList = dto.getCheckResultList();
        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> displayMap = new LinkedHashMap<>();
        long queryStart = System.currentTimeMillis();
        List<TaOtherRecord> poList = list(dto, true);
        log.info("TA其他台账耗时-display查询完成, tempId={}, bizDate={}, recordCount={}, costMs={}",
                dto.getMbmc(), formatDateForLog(dto.getYwrq()), safeSize(poList), costMs(queryStart));

        long parseStart = System.currentTimeMillis();
        int totalRowCount = 0;
        for (TaOtherRecord po : poList) {
            LinkedHashMap<String, List<LinkedHashMap<String, Object>>> taSubDisplayMap = new LinkedHashMap<>();
            try {
                taSubDisplayMap = JSON.unmarshal(po.getContent(), LinkedHashMap.class);
            } catch (Exception e) {
                e.printStackTrace();
            }

            for (String taSubInterface : taSubDisplayMap.keySet()) {
                List<LinkedHashMap<String, Object>> rowList = taSubDisplayMap.get(taSubInterface);
                totalRowCount += safeSize(rowList);
                ListIterator<LinkedHashMap<String, Object>> it = rowList.listIterator();
                while (it.hasNext()) {
                    LinkedHashMap<String, Object> columnMap = it.next();
                    LinkedHashMap<String, Object> newMap = new LinkedHashMap<>();
                    newMap.put("同步状态", ServiceUtil.getCommonService().convertByDicExp(String.valueOf(po.getTbzt()), "TBZT"));
                    newMap.put("同步时间", po.getTbsj() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, po.getTbsj()));
                    newMap.putAll(columnMap);
                    newMap.put("ID", po.getId());
                    newMap.put("生成时间", po.getScsj() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, po.getScsj()));
                    it.set(newMap);

                    if (columnMap.containsKey("核对结果") && !CollectionUtils.isEmpty(checkResultList)) {
                        String checkResultTmp = ObjectUtil.isEmpty(columnMap.get("核对结果")) ? null : (String) columnMap.get("核对结果");
                        if (StringUtil.isEmpty(checkResultTmp) || !checkResultList.contains(checkResultTmp)) {
                            it.remove();
                        }
                    }
                }

                if (displayMap.containsKey(taSubInterface)) {
                    displayMap.get(taSubInterface).addAll(rowList);
                } else {
                    displayMap.put(taSubInterface, rowList);
                }
            }
        }

        String rs = null;
        try {
            long marshalStart = System.currentTimeMillis();
            rs = JSON.marshal(displayMap);
            log.info("TA其他台账耗时-display序列化完成, tempId={}, sheetCount={}, contentLength={}, costMs={}",
                    dto.getMbmc(), safeSize(displayMap), rs == null ? 0 : rs.length(), costMs(marshalStart));
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("TA其他台账耗时-display结束, tempId={}, bizDate={}, recordCount={}, rowCount={}, parseAndAssembleCostMs={}, totalCostMs={}",
                dto.getMbmc(), formatDateForLog(dto.getYwrq()), safeSize(poList), totalRowCount, costMs(parseStart), costMs(totalStart));
        return rs;
    }

    @Override
    public PageResultCommon displayPage(TaOtherRecordDto dto) {
        long totalStart = System.currentTimeMillis();
        List<String> checkResultList = dto.getCheckResultList();
        Set<String> checkResultSet = CollectionUtils.isEmpty(checkResultList)
                ? Collections.emptySet() : new HashSet<>(checkResultList);
        Map<Long, String> syncStatusCache = new HashMap<>();
        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> displayMap = new LinkedHashMap<>();
        long pageStart = System.currentTimeMillis();
        PageResult pr = pageForDisplay(dto);
        log.info("TA其他台账耗时-displayPage分页查询完成, tempId={}, bizDate={}, pageNum={}, pageSize={}, totalSize={}, costMs={}",
                dto.getMbmc(), formatDateForLog(dto.getYwrq()), dto.getPageNum(), dto.getPageSize(), pr.getTotalSize(), costMs(pageStart));
        List<TaOtherRecord> poList = (List<TaOtherRecord>) pr.getContent();

        long parseStart = System.currentTimeMillis();
        long jsonParseCostMs = 0L;
        long dictionaryCostMs = 0L;
        int rawRowCount = 0;
        int displayRowCount = 0;
        for (TaOtherRecord po : poList) {
            LinkedHashMap<String, List<LinkedHashMap<String, Object>>> taSubDisplayMap = new LinkedHashMap<>();
            long jsonParseStart = System.currentTimeMillis();
            try {
                taSubDisplayMap = JSON.unmarshal(po.getContent(), LinkedHashMap.class);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                jsonParseCostMs += costMs(jsonParseStart);
            }

            Long recordId = po.getId();
            String createTime = po.getScsj() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, po.getScsj());
            String syncTime = po.getTbsj() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, po.getTbsj());
            Long syncStatusCode = po.getTbzt();
            String syncStatus = syncStatusCache.get(syncStatusCode);
            if (!syncStatusCache.containsKey(syncStatusCode)) {
                long dictionaryStart = System.currentTimeMillis();
                syncStatus = commonService.convertByDicExp(String.valueOf(syncStatusCode), "TBZT");
                dictionaryCostMs += costMs(dictionaryStart);
                syncStatusCache.put(syncStatusCode, syncStatus);
            }

            for (String taSubInterface : taSubDisplayMap.keySet()) {
                List<LinkedHashMap<String, Object>> rowList = taSubDisplayMap.get(taSubInterface);
                rawRowCount += safeSize(rowList);
                Iterator<LinkedHashMap<String, Object>> it = rowList.iterator();
                while (it.hasNext()) {
                    Map<String, Object> columnMap = it.next();
                    columnMap.put("ID", recordId);
                    columnMap.put("生成时间", createTime);
                    columnMap.put("同步状态", syncStatus);
                    columnMap.put("同步时间", syncTime);

                    if (columnMap.containsKey("核对结果") && !checkResultSet.isEmpty()) {
                        String checkResultTmp = ObjectUtil.isEmpty(columnMap.get("核对结果")) ? null : (String) columnMap.get("核对结果");
                        if (StringUtil.isEmpty(checkResultTmp) || !checkResultSet.contains(checkResultTmp)) {
                            it.remove();
                        }
                    }
                }
                displayRowCount += safeSize(rowList);

                if (displayMap.containsKey(taSubInterface)) {
                    displayMap.get(taSubInterface).addAll(rowList);
                } else {
                    displayMap.put(taSubInterface, rowList);
                }
            }
        }

        PageResultCommon rs = new PageResultCommon();
        rs.setPageNum(pr.getPageNum());
        rs.setPageSize(pr.getPageSize());
        rs.setTotalPages(pr.getTotalPages());
        rs.setTotalSize(pr.getTotalSize());
        try {
            long marshalStart = System.currentTimeMillis();
            rs.setContent(JSON.marshal(displayMap));
            String content = String.valueOf(rs.getContent());
            log.info("TA其他台账耗时-displayPage序列化完成, tempId={}, sheetCount={}, contentLength={}, costMs={}",
                    dto.getMbmc(), safeSize(displayMap), rs.getContent() == null ? 0 : content.length(), costMs(marshalStart));
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("TA其他台账耗时-displayPage结束, tempId={}, bizDate={}, recordCount={}, rawRowCount={}, displayRowCount={}, statusTypeCount={}, jsonParseCostMs={}, dictionaryCostMs={}, parseAndAssembleCostMs={}, totalCostMs={}",
                dto.getMbmc(), formatDateForLog(dto.getYwrq()), safeSize(poList), rawRowCount, displayRowCount,
                syncStatusCache.size(), jsonParseCostMs, dictionaryCostMs, costMs(parseStart), costMs(totalStart));
        return rs;
    }

    @Override
    public PageResult page(TaOtherRecordDto dto) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = getWrapper(dto);
        wrapper.orderByDesc(TaOtherRecord::getId);
        return PageUtils.getPageResult(this.page(PageFactory.jsonPage(dto.getPageNum(), dto.getPageSize()), wrapper));
    }

    PageResult pageForDisplay(TaOtherRecordDto dto) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = getWrapper(dto);
        wrapper.select(TaOtherRecord::getId,
                TaOtherRecord::getContent,
                TaOtherRecord::getScsj,
                TaOtherRecord::getTbzt,
                TaOtherRecord::getTbsj);
        wrapper.orderByDesc(TaOtherRecord::getId);
        return PageUtils.getPageResult(this.page(PageFactory.jsonPage(dto.getPageNum(), dto.getPageSize()), wrapper));
    }

    @Override
    public void add(TaOtherRecord po) {
        this.save(po);
    }

    @Override
    public void addBatch(List<TaOtherRecord> poList) {
        this.saveBatch(poList);
    }

    @Override
    public void update(TaOtherRecord po) {
        this.updateById(po);
    }

    @Override
    public void updateBatch(List<TaOtherRecord> poList) {
        this.updateBatchById(poList);
    }

    @Override
    public void updateSyncStatus(List<Long> ids, Long tbr) {
        LambdaUpdateWrapper<TaOtherRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TaOtherRecord::getId, ids)
                .set(TaOtherRecord::getTbzt, TA_EXPORT_SYNC_STATUS_YES)
                .set(TaOtherRecord::getTbsj, new Date())
                .setSql("LSTBQK = LSTBQK || '同步人：" + tbr + "，同步时间：" + DateUtils.getTime() + "'");
        this.update(null, wrapper);
    }

    @Override
    public void recoverStatus(List<Long> ids, Long tbzt) {
        LambdaUpdateWrapper<TaOtherRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(TaOtherRecord::getId, ids)
                .set(TaOtherRecord::getTbzt, tbzt)
                .set(TaOtherRecord::getTbsj, null);
        this.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(TaOtherRecordDto dto) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = getWrapper(dto);
        // 性能优化：删除关联子表只需要主表 ID，避免读取 CONTENT/CLOB 等完整 JSON。
        List<TaOtherRecord> deletePoList = this.list(wrapper.select(TaOtherRecord::getId));
        for (int i = 0; i < deletePoList.size(); i += 200) {
            List<Long> deleteIdsSub = new ArrayList<>();
            for (int j = i; j < Math.min(i + 200, deletePoList.size()); j++) {
                deleteIdsSub.add(deletePoList.get(j).getId());
            }
            TaOtherRecordContentInterfaceDto deleteInterfaceDto = new TaOtherRecordContentInterfaceDto();
            deleteInterfaceDto.setTpifQtlxtzIds(deleteIdsSub);
            taOtherRecordContentInterfaceService.deleteMapper(deleteInterfaceDto);

            TaOtherRecordContentExcelDto deleteExcelDto = new TaOtherRecordContentExcelDto();
            deleteExcelDto.setTpifQtlxtzIds(deleteIdsSub);
            taOtherRecordContentExcelService.deleteMapper(deleteExcelDto);
        }
        this.remove(getWrapper(dto));
    }

    private LambdaQueryWrapper<TaOtherRecord> getWrapper(TaOtherRecordDto dto) {
        LambdaQueryWrapper<TaOtherRecord> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotNull(dto)) {
            if (ObjectUtil.isNotEmpty(dto.getId())) {
                wrapper.eq(TaOtherRecord::getId, dto.getId());
            }
            if (ObjectUtil.isNotEmpty(dto.getIds())) {
                wrapper.in(TaOtherRecord::getId, dto.getIds());
            }
            if (ObjectUtil.isNotEmpty(dto.getMbsscd())) {
                wrapper.eq(TaOtherRecord::getMbsscd, dto.getMbsscd());
            }
            if (ObjectUtil.isNotEmpty(dto.getMbmc())) {
                wrapper.eq(TaOtherRecord::getMbmc, dto.getMbmc());
            }
            if (ObjectUtil.isNotEmpty(dto.getTbfs())) {
                wrapper.eq(TaOtherRecord::getTbfs, dto.getTbfs());
            }
            if (ObjectUtil.isNotEmpty(dto.getYwrq())) {
                // 性能优化：日期范围与原 TO_CHAR(...)=YYYYMMDD 等价，并可使用普通日期索引。
                applyDayRange(wrapper, TaOtherRecord::getYwrq, dto.getYwrq());
            }
            if (ObjectUtil.isNotEmpty(dto.getScsj())) {
                applyDayRange(wrapper, TaOtherRecord::getScsj, dto.getScsj());
            }
            if (ObjectUtil.isNotEmpty(dto.getTbsj())) {
                applyDayRange(wrapper, TaOtherRecord::getTbsj, dto.getTbsj());
            }
            if (ObjectUtil.isNotEmpty(dto.getTbzt())) {
                wrapper.eq(TaOtherRecord::getTbzt, dto.getTbzt());
            }
            if (ObjectUtil.isNotEmpty(dto.getTbztList())) {
                wrapper.in(TaOtherRecord::getTbzt, dto.getTbztList());
            }
            if (ObjectUtil.isNotEmpty(dto.getTbztNotIn())) {
                wrapper.notIn(TaOtherRecord::getTbzt, dto.getTbztNotIn());
            }
            if (ObjectUtil.isNotEmpty(dto.getUniqueKey())) {
                wrapper.like(TaOtherRecord::getUniqueKey, dto.getUniqueKey());
            }
            if (ObjectUtil.isNotEmpty(dto.getQspcList())) {
                wrapper.in(TaOtherRecord::getTaClearTime, dto.getQspcList());
            }
        }
        return wrapper;
    }

    private void applyDayRange(LambdaQueryWrapper<TaOtherRecord> wrapper,
                               com.baomidou.mybatisplus.core.toolkit.support.SFunction<TaOtherRecord, Date> column,
                               Date date) {
        // [当天 00:00:00, 次日 00:00:00)，保持按自然日查询的原有语义。
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date start = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        wrapper.ge(column, start).lt(column, calendar.getTime());
    }

    private long costMs(long startTime) {
        return System.currentTimeMillis() - startTime;
    }

    private int safeSize(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }

    private int safeSize(Map<?, ?> map) {
        return map == null ? 0 : map.size();
    }

    private String formatDateForLog(Date date) {
        return date == null ? null : DateUtils.parseDateToStr(DateUtils.YYYYMMDD, date);
    }

}

